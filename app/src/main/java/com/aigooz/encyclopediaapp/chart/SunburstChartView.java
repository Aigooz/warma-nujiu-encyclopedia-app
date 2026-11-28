package com.aigooz.encyclopediaapp.chart;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.aigooz.encyclopediaapp.R;

import java.util.ArrayList;
import java.util.List;

/**
 * 账号 → 类型 → 年代的三层内容星环。
 *
 * 网页端的 Sunburst 是结构章节最醒目的组件。手机端使用原生 Canvas 绘制，
 * 支持点按任意扇区查看对应分支，避免为了一个图表引入整套 WebView。
 */
public class SunburstChartView extends View {
    public static class Node {
        public final String label;
        public final List<Node> children = new ArrayList<>();
        public float value;
        public int color;

        public Node(String label, float value) {
            this.label = label;
            this.value = value;
        }
    }

    private static class Slice {
        final Node node;
        final int depth;
        final float start;
        final float sweep;
        final float innerRadius;
        final float outerRadius;

        Slice(Node node, int depth, float start, float sweep, float innerRadius, float outerRadius) {
            this.node = node;
            this.depth = depth;
            this.start = start;
            this.sweep = sweep;
            this.innerRadius = innerRadius;
            this.outerRadius = outerRadius;
        }
    }

    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint centerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint centerTitlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint centerValuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint highlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcBounds = new RectF();
    private final RectF innerArcBounds = new RectF();
    private final Path slicePath = new Path();
    private final List<Slice> lastSlices = new ArrayList<>();
    private Node root;
    private Node selected;
    private float reveal = 1f;
    private ValueAnimator animator;

    public SunburstChartView(Context context) {
        this(context, null);
    }

    public SunburstChartView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SunburstChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        centerPaint.setStyle(Paint.Style.FILL);
        centerPaint.setColor(ContextCompat.getColor(context, R.color.card));
        centerTitlePaint.setTextAlign(Paint.Align.CENTER);
        centerTitlePaint.setColor(ContextCompat.getColor(context, R.color.text_secondary));
        centerValuePaint.setTextAlign(Paint.Align.CENTER);
        centerValuePaint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        centerValuePaint.setColor(ContextCompat.getColor(context, R.color.text_primary));
        highlightPaint.setStyle(Paint.Style.STROKE);
        highlightPaint.setStrokeWidth(dp(2.2f));
        highlightPaint.setColor(0xFFFFFFFF);
    }

    public void setRoot(Node root) {
        this.root = root;
        this.selected = root;
        reveal = 0f;
        if (animator != null) animator.cancel();
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(720L);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(value -> {
            reveal = (float) value.getAnimatedValue();
            invalidate();
        });
        animator.start();
        setContentDescription(root == null ? "暂无内容结构数据"
                : "内容结构星环，共 " + Math.round(root.value) + " 个视频");
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        lastSlices.clear();
        if (getWidth() <= 0 || getHeight() <= 0) return;
        if (root == null || root.value <= 0f || root.children.isEmpty()) {
            drawEmpty(canvas);
            return;
        }

        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float outer = outerRadius();
        float inner = outer * 0.40f;
        float maxDepth = Math.max(1, depth(root, 0) - 1);
        float ring = (outer - inner) / maxDepth;
        labelPaint.setTextSize(sp(9.5f));
        labelPaint.setColor(Color.WHITE);

        for (int i = 0; i < root.children.size(); i++) {
            Node branch = root.children.get(i);
            int color = ChartPalette.color(getContext(), i + 1);
            float sweep = 360f * branch.value / root.value;
            drawNode(canvas, branch, 1, -90f, sweep, cx, cy, inner, ring, maxDepth,
                    color, i);
        }

        centerPaint.setColor(ContextCompat.getColor(getContext(), R.color.insight_surface_alt));
        canvas.drawCircle(cx, cy, inner - dp(4), centerPaint);
        Node focus = selected == null ? root : selected;
        centerTitlePaint.setTextSize(sp(8.5f));
        centerValuePaint.setTextSize(sp(17f));
        canvas.drawText(focus.label == null ? "全部内容" : ellipsize(focus.label, inner * 1.35f,
                centerTitlePaint), cx, cy - dp(3), centerTitlePaint);
        canvas.drawText(String.valueOf(Math.round(focus.value)), cx, cy + dp(18), centerValuePaint);
        centerTitlePaint.setTextSize(sp(7.5f));
        canvas.drawText("个视频", cx, cy + dp(31), centerTitlePaint);
    }

    private void drawNode(Canvas canvas, Node node, int depth, float start, float sweep,
                          float cx, float cy, float inner, float ring, float maxDepth,
                          int baseColor, int branchIndex) {
        if (sweep <= 0f || node.value <= 0f) return;
        float gap = Math.min(1.4f, sweep * 0.025f);
        float innerRadius = inner + (depth - 1) * ring;
        float outerRadius = inner + depth * ring;
        float visibleSweep = Math.max(0f, sweep - gap) * reveal;
        Slice slice = new Slice(node, depth, start + gap / 2f, visibleSweep,
                innerRadius, outerRadius);
        lastSlices.add(slice);

        int color = shade(baseColor, depth - 1, branchIndex);
        arcPaint.setStyle(Paint.Style.FILL);
        arcPaint.setColor(color);
        buildRing(slicePath, cx, cy, innerRadius, outerRadius,
                slice.start, visibleSweep, arcBounds, innerArcBounds);
        canvas.drawPath(slicePath, arcPaint);

        if (node == selected && visibleSweep > 1f) {
            canvas.drawPath(slicePath, highlightPaint);
        }

        float midRadius = (innerRadius + outerRadius) / 2f;
        float labelSpace = Math.max(0f, ring - dp(8));
        float arcSpace = Math.max(0f, midRadius * (float) Math.toRadians(visibleSweep) - dp(8));
        if (visibleSweep >= 13f && Math.min(labelSpace, arcSpace) >= dp(7)) {
            float mid = start + sweep / 2f;
            float maxWidth = Math.max(0f, Math.min(labelSpace, arcSpace));
            String label = ellipsize(node.label == null ? "" : node.label.trim(),
                    maxWidth, labelPaint);
            if (label.isEmpty()) {
                // 环形空间不足以显示文字时仅保留颜色与点按信息，避免标签压到相邻扇区。
            } else {
            canvas.save();
            float rotation = mid;
            if (mid > 90f && mid < 270f) rotation += 180f;
            canvas.rotate(rotation, cx, cy);
            canvas.drawText(label, cx + midRadius, cy + labelPaint.getTextSize() / 3f, labelPaint);
            canvas.restore();
            }
        }

        float childStart = start;
        for (int i = 0; i < node.children.size(); i++) {
            Node child = node.children.get(i);
            float childSweep = sweep * child.value / Math.max(1f, node.value);
            drawNode(canvas, child, depth + 1, childStart, childSweep, cx, cy,
                    inner, ring, maxDepth, baseColor, i);
            childStart += childSweep;
        }
    }

    private void drawEmpty(Canvas canvas) {
        centerTitlePaint.setTextSize(sp(12f));
        canvas.drawText("暂无内容结构数据", getWidth() / 2f, getHeight() / 2f, centerTitlePaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP && !lastSlices.isEmpty()) {
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float outer = outerRadius();
            float dx = event.getX() - cx;
            float dy = event.getY() - cy;
            float radius = (float) Math.sqrt(dx * dx + dy * dy);
            if (radius > outer + dp(4)) return true;
            float angle = (float) Math.toDegrees(Math.atan2(dy, dx));
            if (angle < -90f) angle += 360f;
            for (Slice slice : lastSlices) {
                if (radius >= slice.innerRadius && radius <= slice.outerRadius
                        && inArc(angle, slice.start, slice.sweep)) {
                    selected = slice.node;
                    invalidate();
                    performClick();
                    return true;
                }
            }
        }
        return true;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    private boolean inArc(float angle, float start, float sweep) {
        float normalized = angle;
        while (normalized < start) normalized += 360f;
        return normalized <= start + sweep;
    }

    private int depth(Node node, int current) {
        int result = current;
        for (Node child : node.children) result = Math.max(result, depth(child, current + 1));
        return result;
    }

    private static int shade(int color, int level, int index) {
        if (level <= 0) return color;
        float amount = Math.min(0.32f, level * 0.10f);
        return index % 2 == 0
                ? ChartPalette.blend(color, Color.WHITE, amount)
                : ChartPalette.blend(color, Color.BLACK, amount);
    }

    private String ellipsize(String text, float maxWidth, Paint paint) {
        if (paint.measureText(text) <= maxWidth) return text;
        String ellipsis = "…";
        if (paint.measureText(ellipsis) > maxWidth) return "";
        while (text.length() > 1 && paint.measureText(text + ellipsis) > maxWidth) {
            text = text.substring(0, text.length() - 1);
        }
        return text + ellipsis;
    }

    /** 圆盘始终落在视图中央的正方形内，宽、高和标签留白三者共同约束半径。 */
    private float outerRadius() {
        float longestLabelSide = dp(56);
        return Math.max(1f, Math.min(
                getWidth() / 2f - longestLabelSide,
                getHeight() / 2f - dp(12)));
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private float sp(float value) {
        return android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,
                value, getResources().getDisplayMetrics());
    }

    private void buildRing(Path path, float cx, float cy, float innerRadius,
                           float outerRadius, float start, float sweep,
                           RectF outerBounds, RectF innerBounds) {
        path.reset();
        if (sweep >= 359.8f) {
            path.setFillType(Path.FillType.EVEN_ODD);
            path.addCircle(cx, cy, outerRadius, Path.Direction.CW);
            path.addCircle(cx, cy, innerRadius, Path.Direction.CCW);
            return;
        }

        float end = start + sweep;
        float startRadians = (float) Math.toRadians(start);
        float endRadians = (float) Math.toRadians(end);
        outerBounds.set(cx - outerRadius, cy - outerRadius,
                cx + outerRadius, cy + outerRadius);
        path.arcTo(outerBounds, start, sweep, true);
        path.lineTo(cx + innerRadius * (float) Math.cos(endRadians),
                cy + innerRadius * (float) Math.sin(endRadians));
        innerBounds.set(cx - innerRadius, cy - innerRadius,
                cx + innerRadius, cy + innerRadius);
        path.arcTo(innerBounds, end, -sweep, false);
        path.lineTo(cx + outerRadius * (float) Math.cos(startRadians),
                cy + outerRadius * (float) Math.sin(startRadians));
        path.close();
    }
}
