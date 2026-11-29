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
    public interface OnNodeSelectedListener {
        void onNodeSelected(String label, int count);
    }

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
    private final Paint valueTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcBounds = new RectF();
    private final RectF innerArcBounds = new RectF();
    private final Path slicePath = new Path();
    private final List<Slice> lastSlices = new ArrayList<>();
    private Node root;
    private Node selected;
    private OnNodeSelectedListener selectionListener;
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
        valueTextPaint.setTextAlign(Paint.Align.CENTER);
        valueTextPaint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        valueTextPaint.setTextSize(sp(10f));
        centerTitlePaint.setColor(ContextCompat.getColor(context, R.color.text_secondary));
        centerValuePaint.setTextAlign(Paint.Align.CENTER);
        centerValuePaint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        centerValuePaint.setColor(ContextCompat.getColor(context, R.color.text_primary));
        highlightPaint.setStyle(Paint.Style.STROKE);
        highlightPaint.setStrokeWidth(dp(2.2f));
        highlightPaint.setColor(ContextCompat.getColor(context, R.color.text_primary));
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

    public void setOnNodeSelectedListener(OnNodeSelectedListener listener) {
        this.selectionListener = listener;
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
        float outer = outerRadius(cx, cy);
        float inner = outer * 0.40f;
        float maxDepth = Math.max(1, depth(root, 0));
        float ring = (outer - inner) / Math.max(2f, maxDepth);
        labelPaint.setTextSize(sp(9f));

        for (int i = 0; i < root.children.size(); i++) {
            Node branch = root.children.get(i);
            int color = ChartPalette.color(getContext(), i + 1);
            float sweep = 360f * branch.value / root.value;
            drawNode(canvas, branch, 0, -90f, sweep, cx, cy, inner, ring, maxDepth,
                    color, i);
        }

        centerPaint.setColor(ContextCompat.getColor(getContext(), R.color.insight_surface_alt));
        canvas.drawCircle(cx, cy, inner - dp(4), centerPaint);
        Node focus = selected == null ? root : selected;
        centerTitlePaint.setTextSize(sp(9f));
        centerTitlePaint.setColor(ContextCompat.getColor(getContext(), R.color.text_primary));
        centerValuePaint.setTextSize(sp(18f));
        canvas.drawText(focus.label == null ? "全部内容" : ellipsize(focus.label, inner * 1.35f,
                centerTitlePaint), cx, cy - dp(3), centerTitlePaint);
        canvas.drawText(String.valueOf(Math.round(focus.value)), cx, cy + dp(18), centerValuePaint);
        centerTitlePaint.setTextSize(sp(8f));
        canvas.drawText("个视频", cx, cy + dp(31), centerTitlePaint);

        // 手机端用底部可读的层级摘要替代网页端的悬停提示。
        drawDepthCaption(canvas);
    }

    private void drawNode(Canvas canvas, Node node, int depth, float start, float sweep,
                          float cx, float cy, float inner, float ring, float maxDepth,
                          int baseColor, int branchIndex) {
        if (sweep <= 0f || node.value <= 0f) return;
        float gap = Math.min(1.4f, sweep * 0.025f);
        float innerRadius = inner + depth * ring;
        float outerRadius = inner + (depth + 1) * ring;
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

        /*
         * 网页 ECharts 的径向标签在宽屏上很清楚，但直接照搬到手机窄屏后，
         * 长类型名会横穿相邻扇区并落进更深的内环。移动端改为沿扇区切线排布，
         * 只有完整标签能放进本扇区时才显示；放不下的扇区继续可点按，完整名称
         * 由底部动态摘要展示，避免出现“游…”这类难以辨认的碎片。
         */
        float midRadius = (innerRadius + outerRadius) / 2f;
        float midRadians = (float) Math.toRadians(start + sweep / 2f);
        float arcLength = midRadius * (float) Math.toRadians(visibleSweep) - dp(6);
        float radialSpace = Math.max(0f, ring - dp(6));
        Paint.FontMetrics labelMetrics = labelPaint.getFontMetrics();
        float fontHeight = labelMetrics.bottom - labelMetrics.top;
        String rawLabel = node.label == null ? "" : node.label.trim();
        float textWidth = labelPaint.measureText(rawLabel);
        if (depth <= 1 && visibleSweep >= 24f && radialSpace >= fontHeight
                && rawLabel.length() <= 6 && textWidth <= arcLength) {
            float mid = start + sweep / 2f;
            float anchorX = cx + midRadius * (float) Math.cos(midRadians);
            float anchorY = cy + midRadius * (float) Math.sin(midRadians);
            canvas.save();
            float rotation = mid + 90f;
            while (rotation >= 360f) rotation -= 360f;
            while (rotation < 0f) rotation += 360f;
            if (mid > 90f && mid < 270f) rotation += 180f;
            canvas.rotate(rotation, anchorX, anchorY);
            labelPaint.setColor(ChartContrast.textColor(color));
            canvas.drawText(rawLabel, anchorX,
                    anchorY - (labelMetrics.ascent + labelMetrics.descent) / 2f, labelPaint);
            canvas.restore();
        }

        float childStart = start + gap / 2f;
        for (int i = 0; i < node.children.size(); i++) {
            Node child = node.children.get(i);
            float childSweep = Math.max(0f, (sweep - gap)
                    * child.value / Math.max(1f, node.value));
            drawNode(canvas, child, depth + 1, childStart, childSweep, cx, cy,
                    inner, ring, maxDepth, baseColor, i);
            childStart += childSweep;
        }
    }

    private void drawDepthCaption(Canvas canvas) {
        Node focus = selected == null ? root : selected;
        if (focus == null) return;
        String caption;
        if (focus == root) {
            StringBuilder accountSummary = new StringBuilder();
            for (Node child : root.children) {
                if (accountSummary.length() > 0) accountSummary.append(" · ");
                accountSummary.append(child.label).append(' ')
                        .append(Math.round(child.value));
            }
            caption = accountSummary.length() == 0
                    ? "暂无账号结构" : accountSummary.toString();
        } else {
            caption = focus.label + " · " + Math.round(focus.value) + " 个视频";
        }
        centerTitlePaint.setTextAlign(Paint.Align.CENTER);
        centerTitlePaint.setTextSize(sp(8f));
        centerTitlePaint.setColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
        String shown = ellipsize(caption, getWidth() - dp(24), centerTitlePaint);
        canvas.drawText(shown, getWidth() / 2f, getHeight() - dp(6), centerTitlePaint);
    }

    private void drawEmpty(Canvas canvas) {
        centerTitlePaint.setTextSize(sp(12f));
        centerTitlePaint.setColor(ContextCompat.getColor(getContext(), R.color.text_primary));
        canvas.drawText("暂无内容结构数据", getWidth() / 2f, getHeight() / 2f, centerTitlePaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP && !lastSlices.isEmpty()) {
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float outer = outerRadius(cx, cy);
            float dx = event.getX() - cx;
            float dy = event.getY() - cy;
            float radius = (float) Math.sqrt(dx * dx + dy * dy);
            if (radius > outer + dp(4)) return true;
            if (radius < outer * 0.40f) {
                selected = root;
                setContentDescription("内容结构星环，全部内容，共 "
                        + Math.round(root.value) + " 个视频");
                if (selectionListener != null) {
                    selectionListener.onNodeSelected("全部内容", Math.round(root.value));
                }
                invalidate();
                performClick();
                return true;
            }
            float angle = (float) Math.toDegrees(Math.atan2(dy, dx));
            if (angle < -90f) angle += 360f;
            for (Slice slice : lastSlices) {
                if (radius >= slice.innerRadius && radius <= slice.outerRadius
                        && inArc(angle, slice.start, slice.sweep)) {
                    selected = slice.node;
                    setContentDescription(slice.node.label + "，"
                            + Math.round(slice.node.value) + " 个视频");
                    if (selectionListener != null) {
                        selectionListener.onNodeSelected(slice.node.label,
                                Math.round(slice.node.value));
                    }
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

    /**
     * 星环不使用固定 56dp 左右留白：那样会让圆盘在卡片里显得刻意缩小。
     * 真实标签已经按可用弧长逐段省略，因此圆盘只需避开底部层级摘要。
     */
    private float outerRadius(float cx, float cy) {
        float captionTop = getHeight() - getPaddingBottom() - dp(24);
        return Math.max(1f, Math.min(
                Math.min(cx - getPaddingLeft(), getWidth() - getPaddingRight() - cx)
                        - dp(8),
                captionTop - cy));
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
