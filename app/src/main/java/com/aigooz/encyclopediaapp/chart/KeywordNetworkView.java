package com.aigooz.encyclopediaapp.chart;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.aigooz.encyclopediaapp.R;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 主题关键词关系网络。
 *
 * 网页端使用 ECharts force layout。手机端若照搬，文字会在 360dp 宽度内叠成一团。
 * 这里把复杂的力学网络改成可读的成对主题网络：完整标签在两侧，圆点与连线
 * 保留关系结构，点按任一侧条目都能查看完整摘要。
 */
public class KeywordNetworkView extends View {
    private static final int MAX_NODES = 12;
    private static final int MAX_NARROW_NODES = 10;
    private static final float MIN_CHART_HEIGHT_DP = 312f;
    private static final float MAX_CHART_HEIGHT_DP = 396f;
    private static final float CHIP_HEIGHT_DP = 26f;
    private static final float FOOTER_HEIGHT_DP = 44f;
    private static final float NODE_GAP_DP = 36f;

    public interface OnNodeSelectedListener {
        void onNodeSelected(String keyword, int count, int relationCount);
    }

    public static class Relationship {
        public final String source;
        public final String target;
        public final float weight;

        public Relationship(String source, String target, float weight) {
            this.source = source;
            this.target = target;
            this.weight = weight;
        }
    }

    private static class Placed {
        String label;
        int count;
        int relationCount;
        float x;
        float y;
        float chipLeft;
        float chipTop;
        float chipRight;
        float chipBottom;
        float chipWidth;
        float chipHeight;
        float radius;
        int color;
        int chipFill;
        int chipStroke;
        int chipText;
        final List<String> related = new ArrayList<>();
    }

    private final Paint nodePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint captionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint chipPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint chipStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint chipTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<Relationship> relationships = new ArrayList<>();
    private final List<Placed> layoutNodes = new ArrayList<>();
    private final Map<String, Placed> nodes = new LinkedHashMap<>();
    private final Map<String, List<String>> adjacency = new HashMap<>();
    private String selectedLabel;
    private OnNodeSelectedListener listener;
    private final int touchSlop;
    private float downX;
    private float downY;
    private boolean dragging;

    public KeywordNetworkView(Context context) { this(context, null); }
    public KeywordNetworkView(Context context, @Nullable AttributeSet attrs) { this(context, attrs, 0); }

    public KeywordNetworkView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setClickable(true);
        nodePaint.setStyle(Paint.Style.FILL);
        linkPaint.setStyle(Paint.Style.STROKE);
        captionPaint.setTextSize(sp(9.5f));
        chipPaint.setStyle(Paint.Style.FILL);
        chipStrokePaint.setStyle(Paint.Style.STROKE);
        chipStrokePaint.setStrokeWidth(dp(1));
        chipTextPaint.setTextSize(sp(9.5f));
        chipTextPaint.setTextAlign(Paint.Align.CENTER);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int desired = (int) Math.max(dp(MIN_CHART_HEIGHT_DP),
                Math.min(dp(MAX_CHART_HEIGHT_DP), width * 0.96f));
        setMeasuredDimension(width, resolveSize(desired, heightMeasureSpec));
    }

    public void setData(Map<String, Integer> keywordCounts,
                        List<Relationship> nextRelationships) {
        nodes.clear();
        layoutNodes.clear();
        relationships.clear();
        adjacency.clear();
        selectedLabel = null;
        if (nextRelationships != null) relationships.addAll(nextRelationships);
        if (keywordCounts == null || keywordCounts.isEmpty()) {
            setContentDescription("暂无关键词关系数据");
            requestLayout();
            invalidate();
            return;
        }
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(keywordCounts.entrySet());
        entries.sort(Comparator.comparingInt(
                (Map.Entry<String, Integer> entry) -> entry.getValue()).reversed());
        // 每行左右各放一个主题。窄屏保留 10 个，正常手机 12 个；
        // 每个条目至少获得 48dp 触控高度。
        int limit = Math.min(measurementWidthDp() < 350f
                ? MAX_NARROW_NODES : MAX_NODES, entries.size());
        int max = 1;
        for (int index = 0; index < limit; index++) {
            Map.Entry<String, Integer> entry = entries.get(index);
            max = Math.max(max, entry.getValue());
        }
        for (Relationship relation : relationships) {
            adjacency.computeIfAbsent(relation.source, key -> new ArrayList<>()).add(relation.target);
            adjacency.computeIfAbsent(relation.target, key -> new ArrayList<>()).add(relation.source);
        }
        for (int index = 0; index < limit; index++) {
            Map.Entry<String, Integer> entry = entries.get(index);
            Placed placed = new Placed();
            placed.label = entry.getKey();
            placed.count = entry.getValue();
            placed.relationCount = adjacency.getOrDefault(entry.getKey(), new ArrayList<>()).size();
            placed.color = ChartPalette.color(getContext(), index);
            nodes.put(entry.getKey(), placed);
        }
        setContentDescription(nodes.isEmpty() ? "暂无关键词关系数据"
                : "关键词关系网络，共 " + nodes.size() + " 个主题");
        requestLayout();
        invalidate();
    }

    public void setOnNodeSelectedListener(OnNodeSelectedListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        recalculateLayout(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (nodes.isEmpty()) {
            captionPaint.setTextAlign(Paint.Align.CENTER);
            captionPaint.setTextSize(sp(12));
            captionPaint.setColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
            canvas.drawText("暂无关键词关系数据", getWidth() / 2f, getHeight() / 2f, captionPaint);
            return;
        }
        recalculateLayout(getWidth(), getHeight());
        drawEdges(canvas);
        drawNodes(canvas);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                dragging = false;
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                return true;
            case MotionEvent.ACTION_MOVE:
                if (Math.abs(event.getX() - downX) > touchSlop
                        || Math.abs(event.getY() - downY) > touchSlop) {
                    dragging = true;
                    return false;
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                dragging = false;
                return true;
            case MotionEvent.ACTION_UP:
                if (dragging) {
                    dragging = false;
                    performClick();
                    return true;
                }
            Placed nearest = null;
            float best = Float.MAX_VALUE;
            for (Placed placed : nodes.values()) {
                boolean inChip = event.getX() >= placed.chipLeft
                        && event.getX() <= placed.chipRight
                        && event.getY() >= placed.chipTop
                        && event.getY() <= placed.chipBottom;
                if (inChip) {
                    nearest = placed;
                    break;
                }
                float dx = event.getX() - placed.x;
                float dy = event.getY() - placed.y;
                float distance = (float) Math.sqrt(dx * dx + dy * dy);
                if (distance <= placed.radius + dp(8) && distance < best) {
                    best = distance;
                    nearest = placed;
                }
            }
            selectedLabel = nearest == null ? null : nearest.label;
            if (nearest != null) {
                String related = nearby(nearest);
                setContentDescription(nearest.label + "，出现 " + nearest.count
                        + " 次，关联：" + related);
                if (listener != null) {
                    listener.onNodeSelected(nearest.label, nearest.count,
                            nearest.relationCount);
                }
                android.widget.Toast.makeText(getContext(),
                        nearest.label + " · 出现 " + nearest.count + " 次 · 关联："
                                + related, android.widget.Toast.LENGTH_SHORT).show();
            }
            invalidate();
            performClick();
            return true;
            default:
                return false;
        }
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    private void recalculateLayout(int width, int height) {
        if (nodes.isEmpty() || width <= 0 || height <= 0) return;
        int count = nodes.size();
        int maxCount = 1;
        for (Placed placed : nodes.values()) maxCount = Math.max(maxCount, placed.count);
        List<String> keys = new ArrayList<>(nodes.keySet());
        int rows = Math.max(1, (count + 1) / 2);
        float contentLeft = getPaddingLeft() + dp(4);
        float contentRight = width - getPaddingRight() - dp(4);
        float footerTop = height - getPaddingBottom() - dp(FOOTER_HEIGHT_DP);
        float top = getPaddingTop() + dp(16);
        float bottom = footerTop - dp(14);
        float rowStep = rows <= 1 ? 0f
                : Math.max(dp(CHIP_HEIGHT_DP + 10f), (bottom - top) / (rows - 1));
        float centerX = width / 2f;
        float leftNodeX = centerX - dp(NODE_GAP_DP) / 2f;
        float rightNodeX = centerX + dp(NODE_GAP_DP) / 2f;
        float leftMaxWidth = Math.max(dp(58), leftNodeX - dp(8) - contentLeft);
        float rightMaxWidth = Math.max(dp(58), contentRight - rightNodeX - dp(8));
        layoutNodes.clear();
        for (int i = 0; i < count; i++) {
            Placed node = nodes.get(keys.get(i));
            boolean right = i % 2 == 1;
            int row = i / 2;
            double ratio = maxCount <= 0 ? 0 : Math.sqrt(node.count / (double) maxCount);
            node.radius = dp(10) + (float) ratio * dp(7)
                    + Math.min(dp(3), node.relationCount * dp(0.6f));
            node.radius = Math.min(node.radius, dp(14));
            node.x = right ? rightNodeX : leftNodeX;
            node.y = top + row * rowStep;
            node.chipHeight = dp(CHIP_HEIGHT_DP);
            node.chipTop = node.y - node.chipHeight / 2f;
            node.chipBottom = node.y + node.chipHeight / 2f;
            float maxWidth = right ? rightMaxWidth : leftMaxWidth;
            chipTextPaint.setTextSize(sp(10f));
            String shown = fitText(node.label + "  " + node.count,
                    maxWidth - dp(12), chipTextPaint);
            node.chipWidth = Math.min(maxWidth,
                    Math.max(dp(46), chipTextPaint.measureText(shown) + dp(12)));
            if (right) {
                node.chipRight = contentRight;
                node.chipLeft = node.chipRight - node.chipWidth;
            } else {
                node.chipLeft = contentLeft;
                node.chipRight = node.chipLeft + node.chipWidth;
            }
            node.chipFill = withAlpha(node.color, 0x1C);
            node.chipStroke = withAlpha(node.color, 0x9A);
            // 节点色彩只用于圆点、淡底和边框；文字统一使用主题前景色，
            // 避免浅色主题下黄色、青绿色小字号贴在同色淡底上难以辨认。
            node.chipText = ContextCompat.getColor(getContext(), R.color.text_primary);
            layoutNodes.add(node);
        }
    }

    private int measurementWidthDp() {
        int pixels = getMeasuredWidth() > 0 ? getMeasuredWidth()
                : getResources().getDisplayMetrics().widthPixels;
        return Math.round(pixels / getResources().getDisplayMetrics().density);
    }

    private void drawEdges(Canvas canvas) {
        float maxWeight = 1f;
        for (Relationship relation : relationships) maxWeight = Math.max(maxWeight, relation.weight);
        for (Relationship relation : relationships) {
            Placed source = nodes.get(relation.source);
            Placed target = nodes.get(relation.target);
            if (source == null || target == null) continue;
            boolean active = selectedLabel == null
                    || selectedLabel.equals(relation.source)
                    || selectedLabel.equals(relation.target);
            linkPaint.setColor(withAlpha(selectedLabel == null
                    ? ContextCompat.getColor(getContext(), R.color.chart_grid)
                    : ChartPalette.color(getContext(), 4),
                    selectedLabel == null ? 0xA8 : active ? 0xDD : 0x24));
            linkPaint.setStrokeWidth(dp(0.8f) + dp(2.5f) * relation.weight / maxWeight);
            canvas.drawLine(source.x, source.y, target.x, target.y, linkPaint);
        }
    }

    private void drawNodes(Canvas canvas) {
        for (Placed node : layoutNodes) {
            boolean active = selectedLabel == null || selectedLabel.equals(node.label);
            boolean right = node.x > getWidth() / 2f;
            chipStrokePaint.setStrokeWidth(dp(1));
            chipStrokePaint.setColor(withAlpha(node.color,
                    selectedLabel == null || active ? 0xA0 : 0x30));
            canvas.drawLine(right ? node.chipLeft : node.chipRight, node.y,
                    node.x + (right ? -node.radius : node.radius), node.y, chipStrokePaint);
            nodePaint.setColor(withAlpha(node.color,
                    (selectedLabel == null || active) ? 0xE8 : 0x42));
            canvas.drawCircle(node.x, node.y, node.radius, nodePaint);
            if (selectedLabel != null && active) {
                nodePaint.setStyle(Paint.Style.STROKE);
                nodePaint.setStrokeWidth(dp(2));
                nodePaint.setColor(ChartContrast.textColor(node.color));
                canvas.drawCircle(node.x, node.y, node.radius + dp(2), nodePaint);
                nodePaint.setStyle(Paint.Style.FILL);
            }
            chipPaint.setColor(withAlpha(node.chipFill, selectedLabel == null || active
                    ? (selectedLabel == null ? Color.alpha(node.chipFill) : 0x3C) : 0x10));
            canvas.drawRoundRect(node.chipLeft, node.chipTop, node.chipRight,
                    node.chipBottom, node.chipHeight / 2f, node.chipHeight / 2f,
                    chipPaint);
            chipStrokePaint.setColor(withAlpha(node.chipStroke, selectedLabel == null || active
                    ? (selectedLabel == null ? Color.alpha(node.chipStroke) : 0xF0) : 0x40));
            canvas.drawRoundRect(node.chipLeft, node.chipTop, node.chipRight,
                    node.chipBottom, node.chipHeight / 2f, node.chipHeight / 2f,
                    chipStrokePaint);
            chipTextPaint.setTextSize(sp(10f));
            chipTextPaint.setTextAlign(right ? Paint.Align.RIGHT : Paint.Align.LEFT);
            chipTextPaint.setColor(node.chipText);
            String shown = fitText(node.label + "  " + node.count,
                    node.chipWidth - dp(10), chipTextPaint);
            canvas.drawText(shown, right ? node.chipRight - dp(6) : node.chipLeft + dp(6),
                    node.chipTop + node.chipHeight / 2f
                            + chipTextPaint.getTextSize() / 3f, chipTextPaint);
        }
        drawFooter(canvas);
    }

    private void drawFooter(Canvas canvas) {
        Placed node = selectedLabel == null ? null : nodes.get(selectedLabel);
        float top = getHeight() - getPaddingBottom() - dp(FOOTER_HEIGHT_DP);
        float left = getPaddingLeft() + dp(4);
        float right = getWidth() - getPaddingRight() - dp(4);
        chipPaint.setColor(ContextCompat.getColor(getContext(), R.color.insight_surface_alt));
        canvas.drawRoundRect(left, top, right, getHeight() - getPaddingBottom(),
                dp(9), dp(9), chipPaint);
        captionPaint.setTextAlign(Paint.Align.LEFT);
        captionPaint.setColor(ContextCompat.getColor(getContext(),
                node == null ? R.color.text_secondary : R.color.text_primary));
        captionPaint.setTextSize(sp(10f));
        String first = node == null ? "点按主题查看完整关联与出现次数"
                : node.label + " · " + node.count + " 次 · 关联 " + node.relationCount + " 个主题";
        canvas.drawText(fitText(first, right - left - dp(18), captionPaint),
                left + dp(8), top + dp(16), captionPaint);
        captionPaint.setTextSize(sp(8.5f));
        captionPaint.setColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
        String second = node == null ? "连线越粗，主题在同一标题中共同出现的次数越多"
                : "关联：" + nearby(node);
        canvas.drawText(fitText(second, right - left - dp(18), captionPaint),
                left + dp(8), top + dp(32), captionPaint);
    }

    private String nearby(Placed node) {
        List<String> adjacent = adjacency.getOrDefault(node.label, new ArrayList<>());
        if (adjacent.isEmpty()) return "暂无";
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < Math.min(3, adjacent.size()); i++) {
            if (builder.length() > 0) builder.append(" · ");
            builder.append(adjacent.get(i));
        }
        return builder.toString();
    }

    private String fitText(String label, float maxWidth, Paint paint) {
        if (label == null) return "";
        if (paint.measureText(label) <= maxWidth) return label;
        String ellipsis = "…";
        while (label.length() > 1 && paint.measureText(label + ellipsis) > maxWidth) {
            label = label.substring(0, label.length() - 1);
        }
        if (paint.measureText(label + ellipsis) > maxWidth) return "";
        return label + ellipsis;
    }

    private int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private float sp(float value) {
        return android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,
                value, getResources().getDisplayMetrics());
    }
}
