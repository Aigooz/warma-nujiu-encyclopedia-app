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
    private final Map<String, Node> nodes = new LinkedHashMap<>();
    private final List<Link> links = new ArrayList<>();
    private final Map<String, Placed> placed = new LinkedHashMap<>();
    private final Map<String, String> shortLabels = new LinkedHashMap<>();
    private float total;
    private Placed selected;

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
        setContentDescription(nodes.isEmpty() ? "暂无创作流向数据"
                : "账号、类型与年代之间的创作流向图");
        invalidate();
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
        drawLinks(canvas);
        drawNodes(canvas);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP && !placed.isEmpty()) {
            selected = null;
            for (Placed item : placed.values()) {
                if (item.rect.contains(event.getX(), event.getY())) {
                    selected = item;
                    break;
                }
            }
            if (selected != null) {
                setContentDescription(selected.node.label + "，"
                        + Math.round(valueOf(selected.node.id)) + " 个视频");
            } else {
                setContentDescription("账号、类型与年代之间的创作流向图");
            }
            invalidate();
            performClick();
            return true;
        }
        return true;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    private void placeNodes() {
        placed.clear();
        float labelGutter = Math.min(dp(58), getWidth() * 0.17f);
        float left = getPaddingLeft() + labelGutter;
        float right = getWidth() - getPaddingRight() - labelGutter;
        float top = getPaddingTop() + dp(28);
        float bottom = getHeight() - getPaddingBottom() - dp(12);
        float available = Math.max(1f, bottom - top);
        int layerCount = 3;
        float[] xs = {left, (left + right) / 2f, right};
        float gap = dp(8);

        List<List<Node>> layers = new ArrayList<>();
        for (int layer = 0; layer < layerCount; layer++) layers.add(new ArrayList<>());
        for (Node node : nodes.values()) {
            if (node.layer < 0 || node.layer >= layerCount) continue;
            layers.get(node.layer).add(node);
        }
        for (int layer = 0; layer < layerCount; layer++) {
            List<Node> layerNodes = layers.get(layer);
            if (layerNodes.isEmpty()) continue;
            float layerTotal = 0f;
            for (Node node : layerNodes) layerTotal += valueOf(node.id);
            float reserved = gap * Math.max(0, layerNodes.size() - 1)
                    + dp(10) * layerNodes.size();
            float flexible = Math.max(0f, available - reserved);
            float y = top;
            for (Node node : layerNodes) {
                float height = dp(10) + flexible * valueOf(node.id) / Math.max(1f, layerTotal);
                Placed item = new Placed(node);
                item.rect.set(xs[layer] - dp(6), y, xs[layer] + dp(6), y + height);
                placed.put(node.id, item);
                y += height + gap;
            }
        }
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
        float labelGutter = Math.min(dp(58), getWidth() * 0.17f);
        for (int layer = 0; layer < captions.length; layer++) {
            float x = layer == 0 ? getPaddingLeft() + labelGutter
                    : layer == 1 ? getWidth() / 2f : getWidth() - getPaddingRight() - labelGutter;
            canvas.drawText(captions[layer], x, getPaddingTop() + dp(11), captionPaint);
        }
        for (Placed item : placed.values()) {
            nodePaint.setColor(item.node.color);
            canvas.drawRoundRect(item.rect, dp(6), dp(6), nodePaint);
            if (item == selected) {
                nodePaint.setStyle(Paint.Style.STROKE);
                nodePaint.setStrokeWidth(dp(2.2f));
                nodePaint.setColor(Color.WHITE);
                canvas.drawRoundRect(item.rect, dp(6), dp(6), nodePaint);
                nodePaint.setStyle(Paint.Style.FILL);
            }

            String label = item.node.label;
            labelPaint.setTextSize(sp(9.5f));
            labelPaint.setColor(ContextCompatColor());
            if (item.node.layer == 0) {
                labelPaint.setTextAlign(Paint.Align.RIGHT);
                canvas.drawText(shortLabel(label, item.rect.left - dp(7), labelPaint,
                                Math.max(dp(26), item.rect.left - getPaddingLeft() - dp(7))),
                        item.rect.left - dp(7),
                        item.rect.centerY() + labelPaint.getTextSize() / 3f, labelPaint);
            } else if (item.node.layer == 2) {
                labelPaint.setTextAlign(Paint.Align.LEFT);
                canvas.drawText(shortLabel(label, item.rect.right + dp(7), labelPaint,
                                Math.max(dp(26), getWidth() - getPaddingRight()
                                        - item.rect.right - dp(7))),
                        item.rect.right + dp(7),
                        item.rect.centerY() + labelPaint.getTextSize() / 3f, labelPaint);
            } else {
                drawMiddleLabel(canvas, item, label);
            }
        }
    }

    /**
     * 中间列节点本身是细条，文字放进去会被中文字符宽度挤成竖排。
     * 改用节点右侧的横向胶囊标签，既保留桑基节点的比例，也能看清类型名。
     */
    private void drawMiddleLabel(Canvas canvas, Placed item, String label) {
        float horizontalPadding = dp(5);
        float maxTextWidth = Math.max(dp(26), dp(58) - horizontalPadding * 2);
        labelPaint.setTextAlign(Paint.Align.LEFT);
        labelPaint.setColor(androidx.core.content.ContextCompat.getColor(getContext(),
                com.aigooz.encyclopediaapp.R.color.text_primary));
        String text = shortLabel(label, 0f, labelPaint, maxTextWidth);
        float chipWidth = Math.min(dp(58),
                Math.max(dp(30), labelPaint.measureText(text) + horizontalPadding * 2));
        float chipHeight = dp(18);
        float left = item.rect.right + dp(6);
        float top = item.rect.centerY() - chipHeight / 2f;
        // 右侧留给年代列与标签的文字空间有限，胶囊不能越过画布。
        left = Math.min(left, getWidth() - getPaddingRight() - chipWidth);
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
        canvas.drawText(text, chip.left + horizontalPadding,
                chip.centerY() + labelPaint.getTextSize() / 3f, labelPaint);
    }

    /** 节点标签按可用宽度收缩，避免三列狭窄画布上左右文字溢出。 */
    private String shortLabel(String label, float unused, Paint paint, float maxWidth) {
        if (label == null) return "";
        String key = label + "\u0000" + Math.round(maxWidth);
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
