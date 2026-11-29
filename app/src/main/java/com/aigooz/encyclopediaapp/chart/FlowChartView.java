package com.aigooz.encyclopediaapp.chart;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 三段式流向图：账号 → 类型 → 年代。
 *
 * ECharts 的 Sankey 在 MPAndroidChart 中没有原生替代。这里按数据流宽度绘制
 * 曲线带，保留网页端最关键的「流向」和「占比」信息。
 */
public class FlowChartView extends View {
    public interface OnNodeSelectedListener {
        void onNodeSelected(String label, int count);
    }
    public static class Node {
        public final String id;
        public final String label;
        public final int layer;
        public final int color;

        public Node(String id, String label, int layer, int color) {
            this.id = id;
            this.label = label;
            this.layer = layer;
            this.color = color;
        }
    }

    public static class Link {
        public final String source;
        public final String target;
        public final float value;

        public Link(String source, String target, float value) {
            this.source = source;
            this.target = target;
            this.value = value;
        }
    }

    private static class Placed {
        final Node node;
        final RectF rect = new RectF();
        float incomingOffset;
        float outgoingOffset;

        Placed(Node node) {
            this.node = node;
        }
    }

    private final Paint linkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint nodePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelBackgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint captionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Map<String, Node> nodes = new LinkedHashMap<>();
    private final List<Link> links = new ArrayList<>();
    private final Map<String, Placed> placed = new LinkedHashMap<>();
    private final Map<String, String> shortLabels = new LinkedHashMap<>();
    private final List<List<RectF>> labelSlots = new ArrayList<>();
    private float total;
    private Placed selected;
    private final int touchSlop;
    private float downX;
    private float downY;
    private boolean dragging;
    private OnNodeSelectedListener selectionListener;

    public FlowChartView(Context context) {
        this(context, null);
    }

    public FlowChartView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public FlowChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        labelPaint.setTextSize(sp(9.5f));
        captionPaint.setTextSize(sp(9f));
        captionPaint.setTextAlign(Paint.Align.CENTER);
        selectionPaint.setTextSize(sp(9f));
        selectionPaint.setTextAlign(Paint.Align.LEFT);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    public void setData(List<Node> nextNodes, List<Link> nextLinks) {
        nodes.clear();
        links.clear();
        placed.clear();
        shortLabels.clear();
        selected = null;
        if (nextNodes != null) for (Node node : nextNodes) nodes.put(node.id, node);
        if (nextLinks != null) links.addAll(nextLinks);
        total = 0f;
        for (Link link : links) total += link.value;
        // 同一层的节点按流量从大到小排列，保证长尾聚合块落在底部，
        // 也让三列连线在窄屏上更接近网页端 Sankey 的视觉重心。
        List<Node> orderedNodes = new ArrayList<>(nodes.values());
        orderedNodes.sort((left, right) -> {
            int layerOrder = Integer.compare(left.layer, right.layer);
            if (layerOrder != 0) return layerOrder;
            return Float.compare(valueOf(right.id), valueOf(left.id));
        });
        nodes.clear();
        for (Node node : orderedNodes) nodes.put(node.id, node);
        setContentDescription(nodes.isEmpty() ? "暂无创作流向数据"
                : "账号、类型与年代之间的创作流向图");
        invalidate();
    }

    public void setOnNodeSelectedListener(OnNodeSelectedListener listener) {
        this.selectionListener = listener;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (nodes.isEmpty() || links.isEmpty() || total <= 0f) {
            labelPaint.setTextAlign(Paint.Align.CENTER);
            labelPaint.setTextSize(sp(12f));
            canvas.drawText("暂无创作流向数据", getWidth() / 2f, getHeight() / 2f, labelPaint);
            return;
        }
        placeNodes();
        computeLabelSlots();
        drawLinks(canvas);
        drawNodes(canvas);
        drawSelectionSummary(canvas);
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
            if (placed.isEmpty()) return true;
            selected = null;
            for (Placed item : placed.values()) {
                if (event.getX() >= item.rect.left - dp(8)
                        && event.getX() <= item.rect.right + dp(8)
                        && event.getY() >= item.rect.top - dp(3)
                        && event.getY() <= item.rect.bottom + dp(3)) {
                    selected = item;
                    break;
                }
            }
            if (selected != null) {
                setContentDescription(selected.node.label + "，"
                        + Math.round(valueOf(selected.node.id)) + " 个视频");
                if (selectionListener != null) {
                    selectionListener.onNodeSelected(selected.node.label,
                            Math.round(valueOf(selected.node.id)));
                }
            } else {
                setContentDescription("账号、类型与年代之间的创作流向图");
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

    private void placeNodes() {
        placed.clear();
        float labelGutter = labelGutter(getWidth());
        float left = getPaddingLeft() + labelGutter;
        float right = getWidth() - getPaddingRight() - labelGutter;
        float top = getPaddingTop() + dp(28);
        float bottom = getHeight() - getPaddingBottom() - dp(12);
        float available = Math.max(1f, bottom - top);
        int layerCount = 3;
        float[] xs = {left, (left + right) / 2f, right};
        float gap = dp(5);

        List<List<Node>> layers = new ArrayList<>();
        for (int layer = 0; layer < layerCount; layer++) layers.add(new ArrayList<>());
        for (Node node : nodes.values()) {
            if (node.layer < 0 || node.layer >= layerCount) continue;
            layers.get(node.layer).add(node);
        }
        // 小节点也必须有足够的垂直空间容纳标签；空间不足时压缩基础高度，
        // 而不是把全部余量都分给最大的节点。
        int largestLayer = 1;
        for (int layer = 0; layer < layerCount; layer++) {
            largestLayer = Math.max(largestLayer, layers.get(layer).size());
        }
        float minHeight = Math.min(dp(7), Math.max(dp(3),
                (available - gap * Math.max(0, largestLayer - 1))
                        / Math.max(1, largestLayer) - dp(1)));
        for (int layer = 0; layer < layerCount; layer++) {
            List<Node> layerNodes = layers.get(layer);
            if (layerNodes.isEmpty()) continue;
            float layerTotal = 0f;
            for (Node node : layerNodes) layerTotal += valueOf(node.id);
            float reserved = gap * Math.max(0, layerNodes.size() - 1)
                    + dp(7) * layerNodes.size();
            float flexible = Math.max(0f, available - reserved);
            float y = top;
            for (Node node : layerNodes) {
                float height = Math.min(
                        minHeight + flexible * valueOf(node.id) / Math.max(1f, layerTotal),
                        available / Math.max(1, layerNodes.size()));
                Placed item = new Placed(node);
                item.rect.set(xs[layer] - dp(5), y, xs[layer] + dp(5), y + height);
                placed.put(node.id, item);
                y += height + gap;
            }
        }
    }

    /**
     * 手机端三列主图必须保留足够宽度，同时给两侧账号和年代留出可换行的标签区。
     * 小屏约 46–92dp，且最多占画布四分之一，避免图表本体被标签挤扁。
     */
    private float labelGutter(float width) {
        return Math.max(dp(23), Math.min(dp(92), width * 0.25f));
    }

    private void drawLinks(Canvas canvas) {
        linkPaint.setStyle(Paint.Style.FILL);
        for (Link link : links) {
            Placed source = placed.get(link.source);
            Placed target = placed.get(link.target);
            if (source == null || target == null) continue;
            float sourceValue = Math.max(0.001f, valueOf(source.node.id));
            float targetValue = Math.max(0.001f, valueOf(target.node.id));
            float sourceThickness = source.rect.height() * Math.max(0.06f, link.value / sourceValue);
            float targetThickness = target.rect.height() * Math.max(0.06f, link.value / targetValue);
            float sx = source.rect.right;
            float tx = target.rect.left;
            float syTop = source.rect.top + source.outgoingOffset;
            float syBottom = syTop + sourceThickness;
            float tyTop = target.rect.top + target.incomingOffset;
            float tyBottom = tyTop + targetThickness;
            float middle = (sx + tx) / 2f;

            Path path = new Path();
            path.moveTo(sx, syTop);
            path.cubicTo(middle, syTop, middle, tyTop, tx, tyTop);
            path.lineTo(tx, tyBottom);
            path.cubicTo(middle, tyBottom, middle, syBottom, sx, syBottom);
            path.close();
            int from = withAlpha(source.node.color, 66);
            int to = withAlpha(target.node.color, 58);
            if (Math.abs(tx - sx) < 1f) {
                linkPaint.setShader(null);
                linkPaint.setColor(from);
            } else {
                linkPaint.setShader(new LinearGradient(sx, 0f, tx, 0f, from, to,
                        Shader.TileMode.CLAMP));
            }
            canvas.drawPath(path, linkPaint);
            linkPaint.setShader(null);

            source.outgoingOffset += sourceThickness;
            target.incomingOffset += targetThickness;
        }
    }

    private void drawNodes(Canvas canvas) {
        String[] captions = {"账号", "内容类型", "年代"};
        captionPaint.setTextSize(sp(9f));
        captionPaint.setColor(ContextCompatColor());
        float labelGutter = labelGutter(getWidth());
        for (int layer = 0; layer < captions.length; layer++) {
            float x = layer == 0 ? getPaddingLeft() + labelGutter
                    : layer == 1 ? getWidth() / 2f : getWidth() - getPaddingRight() - labelGutter;
            canvas.drawText(captions[layer], x, getPaddingTop() + dp(11), captionPaint);
        }
        int sideIndex = 0;
        int middleIndex = 0;
        int rightIndex = 0;
        for (Placed item : placed.values()) {
            nodePaint.setColor(item.node.color);
            canvas.drawRoundRect(item.rect, dp(6), dp(6), nodePaint);
            if (item == selected) {
                nodePaint.setStyle(Paint.Style.STROKE);
                nodePaint.setStrokeWidth(dp(2.2f));
                nodePaint.setColor(ChartContrast.textColor(item.node.color));
                canvas.drawRoundRect(item.rect, dp(6), dp(6), nodePaint);
                nodePaint.setStyle(Paint.Style.FILL);
            }

            String label = item.node.label;
            labelPaint.setTextSize(sp(9.5f));
            labelPaint.setColor(ContextCompatColor());
            if (item.node.layer == 0) {
                drawSideLabel(canvas, item, label, true,
                        slot(labelSlots.get(0), sideIndex++));
            } else if (item.node.layer == 2) {
                drawSideLabel(canvas, item, label, false,
                        slot(labelSlots.get(2), rightIndex++));
            } else {
                drawMiddleLabel(canvas, item, label,
                        slot(labelSlots.get(1), middleIndex++));
            }
        }
    }

    private RectF slot(List<RectF> slots, int index) {
        return index >= 0 && index < slots.size() ? slots.get(index) : null;
    }

    /**
     * 中间类型的胶囊标签不能各自围绕节点中心绘制：窄屏或大字号下相邻标签
     * 会覆盖。先按节点顺序把可用高度划成互斥槽位，再让文字在槽内垂直居中，
     * 既保持 Connector 与节点的对应关系，也不牺牲任何类型的可读性。
     */
    private void computeLabelSlots() {
        labelSlots.clear();
        for (int layer = 0; layer < 3; layer++) labelSlots.add(new ArrayList<>());
        if (placed.isEmpty()) return;

        float top = getPaddingTop() + dp(28);
        float bottom = getHeight() - getPaddingBottom() - dp(12);
        float totalHeight = Math.max(1f, bottom - top);

        List<Placed> middle = orderedLayer(1);
        if (!middle.isEmpty()) {
            labelPaint.setTextSize(sp(9.5f));
            float rightColumnLeft = getWidth() - getPaddingRight();
            for (Placed candidate : placed.values()) {
                if (candidate.node.layer == 2) {
                    rightColumnLeft = Math.min(rightColumnLeft, candidate.rect.left);
                }
            }
            float chipLeft = middle.get(0).rect.right + dp(6);
            float maxChipWidth = Math.max(dp(34),
                    rightColumnLeft - dp(7) - chipLeft);
            float maxTextWidth = Math.max(dp(22),
                    maxChipWidth - dp(5) * 2);
            float totalWeight = 0f;
            float[] weights = new float[middle.size()];
            float[] minimums = new float[middle.size()];
            Paint.FontMetrics metrics = labelPaint.getFontMetrics();
            float lineHeight = metrics.bottom - metrics.top + dp(1);
            for (int i = 0; i < middle.size(); i++) {
                String[] lines = wrapSideLabel(middle.get(i).node.label,
                        labelPaint, maxTextWidth);
                weights[i] = middle.get(i).rect.height();
                minimums[i] = lines.length > 1
                        ? lineHeight * lines.length + dp(8) : dp(22);
                totalWeight += weights[i];
            }
            float gaps = dp(3) * Math.max(0, middle.size() - 1);
            float flexible = Math.max(0f, totalHeight - gaps);
            float minimumTotal = 0f;
            for (float minimum : minimums) minimumTotal += minimum;
            if (minimumTotal > flexible) {
                float scale = flexible / Math.max(1f, minimumTotal);
                for (int i = 0; i < minimums.length; i++) minimums[i] *= scale;
                totalWeight = 0f;
            }
            float spare = Math.max(0f, flexible - minimumTotal);
            float y = top;
            for (int i = 0; i < middle.size(); i++) {
                float height = minimums[i];
                if (minimumTotal <= flexible) {
                    height += spare * weights[i] / Math.max(1f, totalWeight);
                }
                labelSlots.get(1).add(new RectF(chipLeft, y,
                        chipLeft + maxChipWidth, y + height));
                y += height + dp(3);
            }
        }

        List<Placed> side = orderedLayer(0);
        float sideGap = dp(2);
        float sideHeight = Math.min(dp(34), (totalHeight
                - sideGap * Math.max(0, side.size() - 1)) / Math.max(1, side.size()));
        float sideY = top;
        for (Placed item : side) {
            labelSlots.get(0).add(new RectF(0f, sideY,
                    item.rect.left - dp(7), sideY + sideHeight));
            sideY += sideHeight + sideGap;
        }

        List<Placed> right = orderedLayer(2);
        sideHeight = Math.min(dp(34), (totalHeight
                - sideGap * Math.max(0, right.size() - 1)) / Math.max(1, right.size()));
        sideY = top;
        for (Placed item : right) {
            labelSlots.get(2).add(new RectF(item.rect.right + dp(7), sideY,
                    getWidth() - getPaddingRight(), sideY + sideHeight));
            sideY += sideHeight + sideGap;
        }
    }

    private List<Placed> orderedLayer(int layer) {
        List<Placed> result = new ArrayList<>();
        for (Placed item : placed.values()) {
            if (item.node.layer == layer) result.add(item);
        }
        return result;
    }

    /**
     * 账号名和「2025–2029」在窄屏或大字号下改为两行，并继续按真实字宽省略。
     * 两侧标签围绕节点中心垂直排列，避免小节点因固定基线而上移。
     */
    private void drawSideLabel(Canvas canvas, Placed item, String label, boolean leftSide,
                               RectF slot) {
        float gap = dp(7);
        float maxWidth = leftSide
                ? Math.max(dp(22), item.rect.left - getPaddingLeft() - gap)
                : Math.max(dp(22), getWidth() - getPaddingRight() - item.rect.right - gap);
        String[] lines = wrapSideLabel(label, labelPaint, maxWidth);
        Paint.FontMetrics metrics = labelPaint.getFontMetrics();
        float lineHeight = metrics.bottom - metrics.top + dp(0.5f);
        float x = leftSide ? item.rect.left - gap : item.rect.right + gap;
        labelPaint.setTextAlign(leftSide ? Paint.Align.RIGHT : Paint.Align.LEFT);
        float centerY = slot == null ? item.rect.centerY() : slot.centerY();
        for (int index = 0; index < lines.length; index++) {
            float lineCenter = centerY
                    + (index - (lines.length - 1) / 2f) * lineHeight;
            float baseline = lineCenter - (metrics.ascent + metrics.descent) / 2f;
            canvas.drawText(lines[index], x, baseline, labelPaint);
        }
    }

    /**
     * 优先在破折号、开括号或空格处断行；没有自然断点时按字形宽度选择最均衡的
     * 两段。每一行仍会独立省略，确保不会越出左右标签槽。
     */
    private String[] wrapSideLabel(String label, Paint paint, float maxWidth) {
        String text = label == null ? "" : label.trim();
        if (text.isEmpty()) return new String[]{""};
        if (paint.measureText(text) <= maxWidth) return new String[]{text};

        int preferred = preferredBreak(text, paint, maxWidth);
        if (preferred > 0 && preferred < text.length()) {
            String first = shortLabel(text.substring(0, preferred).trim(), 0f, paint, maxWidth);
            String second = shortLabel(text.substring(preferred).trim(), 0f, paint, maxWidth);
            if (!first.isEmpty() && !second.isEmpty()) return new String[]{first, second};
        }

        int balanced = balancedBreak(text, paint, maxWidth);
        if (balanced <= 0 || balanced >= text.length()) balanced = text.length() / 2;
        String first = shortLabel(text.substring(0, balanced).trim(), 0f, paint, maxWidth);
        String second = shortLabel(text.substring(balanced).trim(), 0f, paint, maxWidth);
        return new String[]{first, second};
    }

    private int preferredBreak(String text, Paint paint, float maxWidth) {
        String punctuation = "–-（( ";
        int midpoint = text.length() / 2;
        int best = -1;
        int bestDistance = Integer.MAX_VALUE;
        for (int index = 1; index < text.length(); index++) {
            if (Character.isLowSurrogate(text.charAt(index))) continue;
            if (punctuation.indexOf(text.charAt(index)) < 0) continue;
            int split = text.charAt(index) == ' ' ? index + 1 : index;
            String first = text.substring(0, split).trim();
            String second = text.substring(split).trim();
            if (first.isEmpty() || second.isEmpty()
                    || paint.measureText(first) > maxWidth
                    || paint.measureText(second) > maxWidth) continue;
            int distance = Math.abs(split - midpoint);
            if (distance < bestDistance) {
                best = split;
                bestDistance = distance;
            }
        }
        return best;
    }

    private int balancedBreak(String text, Paint paint, float maxWidth) {
        int best = -1;
        float bestBalance = Float.MAX_VALUE;
        for (int index = 1; index < text.length(); index++) {
            if (Character.isLowSurrogate(text.charAt(index))) continue;
            float firstWidth = paint.measureText(text.substring(0, index).trim());
            float secondWidth = paint.measureText(text.substring(index).trim());
            if (firstWidth > maxWidth || secondWidth > maxWidth) continue;
            float balance = Math.abs(firstWidth - secondWidth);
            if (balance < bestBalance) {
                best = index;
                bestBalance = balance;
            }
        }
        return best;
    }

    private void drawSelectionSummary(Canvas canvas) {
        if (selected == null) return;
        selectionPaint.setColor(androidx.core.content.ContextCompat.getColor(getContext(),
                com.aigooz.encyclopediaapp.R.color.text_primary));
        String detail = selected.node.label + " · "
                + Math.round(valueOf(selected.node.id)) + " 个视频";
        selectionPaint.setTextSize(sp(8.5f));
        String shown = shortLabel(detail, 0f, selectionPaint,
                getWidth() - getPaddingLeft() - getPaddingRight() - dp(16));
        labelBackgroundPaint.setColor(androidx.core.content.ContextCompat.getColor(getContext(),
                com.aigooz.encyclopediaapp.R.color.insight_surface_alt));
        RectF chip = new RectF(getPaddingLeft() + dp(8), getPaddingTop() + dp(2),
                getPaddingLeft() + dp(8) + selectionPaint.measureText(shown) + dp(12),
                getPaddingTop() + dp(20));
        canvas.drawRoundRect(chip, dp(9), dp(9), labelBackgroundPaint);
        canvas.drawText(shown, chip.left + dp(6),
                chip.centerY() + selectionPaint.getTextSize() / 3f, selectionPaint);
    }

    /**
     * 中间列节点本身是细条，文字放进去会被中文字符宽度挤成竖排。
     * 改用节点右侧的横向胶囊标签，既保留桑基节点的比例，也能看清类型名。
     */
    private void drawMiddleLabel(Canvas canvas, Placed item, String label, RectF slot) {
        float horizontalPadding = dp(5);
        float rightColumnLeft = getWidth() - getPaddingRight();
        for (Placed candidate : placed.values()) {
            if (candidate.node.layer == 2) {
                rightColumnLeft = Math.min(rightColumnLeft, candidate.rect.left);
            }
        }
        float chipLeft = item.rect.right + dp(6);
        float maxChipWidth = Math.max(dp(34), rightColumnLeft - dp(7) - chipLeft);
        float maxTextWidth = Math.max(dp(22), maxChipWidth - horizontalPadding * 2);
        labelPaint.setTextAlign(Paint.Align.LEFT);
        labelPaint.setColor(androidx.core.content.ContextCompat.getColor(getContext(),
                com.aigooz.encyclopediaapp.R.color.text_primary));
        String[] lines = wrapSideLabel(label, labelPaint, maxTextWidth);
        float measured = 0f;
        for (String line : lines) {
            measured = Math.max(measured, labelPaint.measureText(line));
        }
        float chipWidth = Math.min(maxChipWidth,
                Math.max(dp(30), measured + horizontalPadding * 2));
        Paint.FontMetrics metrics = labelPaint.getFontMetrics();
        float lineHeight = metrics.bottom - metrics.top + dp(1);
        float stripHeight = slot == null ? item.rect.height() : slot.height();
        float reservedHeight = stripHeight - dp(3);
        float maxChipHeight = lines.length > 1
                ? lineHeight * lines.length + dp(6) : dp(18);
        float chipHeight = Math.min(maxChipHeight, Math.max(dp(18), reservedHeight));
        float left = chipLeft;
        float top = (slot == null ? item.rect.centerY() : slot.centerY())
                - chipHeight / 2f;
        RectF chip = new RectF(left, top, left + chipWidth, top + chipHeight);
        labelBackgroundPaint.setStyle(Paint.Style.FILL);
        labelBackgroundPaint.setColor(androidx.core.content.ContextCompat.getColor(getContext(),
                com.aigooz.encyclopediaapp.R.color.insight_surface_alt));
        canvas.drawRoundRect(chip, chipHeight / 2f, chipHeight / 2f, labelBackgroundPaint);
        labelBackgroundPaint.setStyle(Paint.Style.STROKE);
        labelBackgroundPaint.setStrokeWidth(dp(1));
        labelBackgroundPaint.setColor(androidx.core.content.ContextCompat.getColor(getContext(),
                com.aigooz.encyclopediaapp.R.color.insight_card_border));
        canvas.drawRoundRect(chip, chipHeight / 2f, chipHeight / 2f, labelBackgroundPaint);
        labelBackgroundPaint.setStyle(Paint.Style.FILL);
        float firstCenter = chip.centerY()
                - (lines.length - 1) * lineHeight / 2f;
        for (int i = 0; i < lines.length; i++) {
            float baseline = firstCenter + i * lineHeight
                    - (metrics.ascent + metrics.descent) / 2f;
            canvas.drawText(lines[i], chip.left + horizontalPadding, baseline, labelPaint);
        }
    }

    /** 节点标签按可用宽度收缩，避免三列狭窄画布上左右文字溢出。 */
    private String shortLabel(String label, float unused, Paint paint, float maxWidth) {
        if (label == null) return "";
        if (maxWidth < paint.measureText("…")) return "";
        String key = label + "\u0000" + Math.round(maxWidth)
                + "\u0000" + Math.round(paint.getTextSize() * 10f);
        String cached = shortLabels.get(key);
        if (cached != null) return cached;
        if (paint.measureText(label) <= maxWidth) {
            shortLabels.put(key, label);
            return label;
        }
        String ellipsis = "…";
        String result = label;
        while (result.length() > 1
                && paint.measureText(result + ellipsis) > maxWidth) {
            result = result.substring(0, result.length() - 1);
        }
        result += ellipsis;
        shortLabels.put(key, result);
        return result;
    }

    private float valueOf(String id) {
        float outgoing = 0f;
        float incoming = 0f;
        for (Link link : links) {
            if (id.equals(link.source)) outgoing += link.value;
            if (id.equals(link.target)) incoming += link.value;
        }
        // 中间节点同时有入流和出流，取较大的一侧作为节点总流量，
        // 不能把两者相加，否则它会在布局中比两端节点宽得不合比例。
        return Math.max(outgoing, incoming);
    }

    private int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    private int ContextCompatColor() {
        return androidx.core.content.ContextCompat.getColor(getContext(),
                com.aigooz.encyclopediaapp.R.color.text_secondary);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private float sp(float value) {
        return android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,
                value, getResources().getDisplayMetrics());
    }
}
