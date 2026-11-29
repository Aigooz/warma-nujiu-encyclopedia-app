package com.aigooz.encyclopediaapp.chart;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.aigooz.encyclopediaapp.R;

import java.util.ArrayList;
import java.util.List;

/**
 * 紧凑的时间×分类堆叠图。
 *
 * 网页端的「年度 × 类型」矩阵在手机上会被压成几十根细柱。这里把同一年的类型
 * 聚合成可点按的彩色柱段，并在下方保留图例，让用户仍能看清楚结构演变。
 */
public class ChromogramView extends View {
    public interface OnColumnSelectedListener {
        void onColumnSelected(String column, String detail);
    }

    public static class Segment {
        public final int category;
        public float value;

        public Segment(int category, float value) {
            this.category = category;
            this.value = value;
        }
    }

    public static class Column {
        public final String label;
        public final List<Segment> segments = new ArrayList<>();

        public Column(String label) {
            this.label = label;
        }
    }

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mutedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private List<Column> columns = new ArrayList<>();
    private List<String> categories = new ArrayList<>();
    private int[] colors = new int[0];
    private int selected = -1;
    private OnColumnSelectedListener listener;
    private final int touchSlop;
    private float downX;
    private float downY;
    private boolean dragging;

    public ChromogramView(Context context) { this(context, null); }
    public ChromogramView(Context context, @Nullable AttributeSet attrs) { this(context, attrs, 0); }

    public ChromogramView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setClickable(true);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(sp(10));
        mutedPaint.setTextSize(sp(9));
        mutedPaint.setTextAlign(Paint.Align.CENTER);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    public void setData(List<Column> columns, List<String> categories, int[] colors) {
        this.columns = columns == null ? new ArrayList<>() : columns;
        this.categories = categories == null ? new ArrayList<>() : categories;
        this.colors = colors == null ? new int[0] : colors;
        selected = -1;
        requestLayout();
        invalidate();
    }

    public void setOnColumnSelectedListener(OnColumnSelectedListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int desired = (int) Math.max(dp(200), Math.min(dp(260), width * 0.78f));
        setMeasuredDimension(width, resolveSize(desired, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (columns.isEmpty()) {
            mutedPaint.setTextAlign(Paint.Align.CENTER);
            mutedPaint.setColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
            mutedPaint.setTextSize(sp(12));
            canvas.drawText("暂无年度类型数据", getWidth() / 2f, getHeight() / 2f, mutedPaint);
            return;
        }
        float legendHeight = legendHeight(getWidth());
        float left = getPaddingLeft() + dp(26);
        float right = getWidth() - getPaddingRight() - dp(8);
        float top = getPaddingTop() + dp(12);
        float bottom = getHeight() - getPaddingBottom() - legendHeight;
        float chartWidth = Math.max(1f, right - left);
        float chartHeight = Math.max(1f, bottom - top);

        float max = 1f;
        for (Column column : columns) {
            float total = 0;
            for (Segment segment : column.segments) total += segment.value;
            max = Math.max(max, total);
        }
        int count = columns.size();
        float gap = count > 20 ? dp(1) : dp(4);
        float barWidth = Math.max(minBarWidth(), Math.min(dp(30),
                (chartWidth - gap * (count - 1)) / Math.max(1, count)));
        float startX = left + (chartWidth - barWidth * count - gap * (count - 1)) / 2f;

        // 基线
        mutedPaint.setColor(ContextCompat.getColor(getContext(), R.color.chart_grid));
        mutedPaint.setStrokeWidth(dp(1));
        canvas.drawLine(left, bottom, right, bottom, mutedPaint);

        for (int i = 0; i < count; i++) {
            Column column = columns.get(i);
            float x = startX + i * (barWidth + gap);
            float y = bottom;
            float total = 0;
            for (Segment segment : column.segments) total += segment.value;
            for (Segment segment : column.segments) {
                float height = Math.max(0.6f, chartHeight * segment.value / max);
                int color = colors.length == 0 ? ChartPalette.color(getContext(), segment.category)
                        : colors[Math.floorMod(segment.category, colors.length)];
                barPaint.setColor(i == selected ? ChartPalette.blend(color, Color.WHITE, 0.10f) : color);
                rect.set(x, y - height, x + barWidth, y);
                canvas.drawRect(rect, barPaint);
                y -= height;
            }
            if (i == selected) {
                barPaint.setStyle(Paint.Style.STROKE);
                barPaint.setStrokeWidth(dp(1.5f));
                barPaint.setColor(ContextCompat.getColor(getContext(), R.color.text_primary));
                rect.set(x - dp(2), top, x + barWidth + dp(2), bottom);
                canvas.drawRect(rect, barPaint);
                barPaint.setStyle(Paint.Style.FILL);
            }
            textPaint.setColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
            textPaint.setTextAlign(Paint.Align.CENTER);
            boolean showLabel = count <= 8 || i % Math.max(1, count / 6) == 0
                    || i == count - 1;
            float labelWidth = textPaint.measureText(column.label);
            if (showLabel && barWidth + gap >= labelWidth + dp(2)) {
                String label = column.label.length() > 4
                        ? column.label.substring(Math.max(0, column.label.length() - 2)) : column.label;
                canvas.drawText(label, x + barWidth / 2f, bottom + dp(15), textPaint);
            }
        }
        drawLegend(canvas, left, getHeight() - getPaddingBottom() - legendHeight + dp(6));
    }

    private void drawLegend(Canvas canvas, float left, float top) {
        int limit = Math.min(categories.size(), 8);
        float available = getWidth() - getPaddingRight() - left;
        int columns = legendColumns(available);
        float cellWidth = available / columns;
        int total = limit + (categories.size() > limit ? 1 : 0);
        mutedPaint.setTextSize(sp(9));
        for (int i = 0; i < total; i++) {
            int column = i % columns;
            int row = i / columns;
            float x = left + column * cellWidth;
            float y = top + row * dp(20);
            int color = i < limit
                    ? (colors.length == 0 ? ChartPalette.color(getContext(), i)
                    : colors[Math.floorMod(i, colors.length)])
                    : ContextCompat.getColor(getContext(), R.color.text_secondary);
            mutedPaint.setColor(color);
            rect.set(x, y + dp(2), x + dp(7), y + dp(9));
            canvas.drawRoundRect(rect, dp(2), dp(2), mutedPaint);
            mutedPaint.setColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
            mutedPaint.setTextAlign(Paint.Align.LEFT);
            String label = i < limit ? abbreviate(categories.get(i), cellWidth - dp(20))
                    : "其他 " + (categories.size() - limit) + " 类";
            canvas.drawText(label, x + dp(11), y + dp(9), mutedPaint);
        }
    }

    /** 图例按实际换行数预留高度，避免第三行盖住柱体或越过卡片底部。 */
    private float legendHeight(int width) {
        if (categories.isEmpty()) return dp(30);
        int limit = Math.min(categories.size(), 8);
        float left = getPaddingLeft() + dp(26);
        float available = Math.max(dp(40), width - getPaddingRight() - left);
        int columns = legendColumns(available);
        int total = limit + (categories.size() > limit ? 1 : 0);
        int rows = Math.max(1, (total + columns - 1) / columns);
        return dp(8) + rows * dp(20);
    }

    private int legendColumns(float available) {
        // 360dp 宽度下 130dp 只能排两列，9 个类型会占五行并显著压缩柱体。
        // 100dp 仍能容纳“色块 + 3～4 个汉字 + 省略号”，普通手机可稳定放三列。
        return Math.max(1, Math.min(4, (int) (available / dp(100))));
    }

    private String abbreviate(String label, float maxWidth) {
        if (label == null) return "";
        if (mutedPaint.measureText(label) <= maxWidth) return label;
        String result = label;
        while (result.length() > 1 && mutedPaint.measureText(result + "…") > maxWidth) {
            result = result.substring(0, result.length() - 1);
        }
        return result + "…";
    }

    /** Keep dense year labels from colliding when the system font is enlarged. */
    private float minBarWidth() {
        return Math.min(dp(5f), Math.max(dp(3f), textPaint.getTextSize() * 0.28f));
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
            if (columns.isEmpty()) return true;
            float left = getPaddingLeft() + dp(26);
            float right = getWidth() - getPaddingRight() - dp(8);
            float chartWidth = Math.max(1f, right - left);
            int count = columns.size();
            float gap = count > 20 ? dp(1) : dp(4);
            float barWidth = Math.max(minBarWidth(), Math.min(dp(30),
                    (chartWidth - gap * (count - 1)) / Math.max(1, count)));
            float startX = left + (chartWidth - barWidth * count - gap * (count - 1)) / 2f;
            selected = (int) ((event.getX() - startX) / Math.max(1f, barWidth + gap));
            if (selected < 0 || selected >= count) selected = -1;
            if (selected >= 0) {
                Column column = columns.get(selected);
                StringBuilder detail = new StringBuilder();
                for (Segment segment : column.segments) {
                    if (detail.length() > 0) detail.append(" · ");
                    String category = segment.category >= 0 && segment.category < categories.size()
                            ? categories.get(segment.category) : "未知";
                    detail.append(category).append(" ").append(Math.round(segment.value));
                }
                setContentDescription(column.label + "：" + detail);
                if (listener != null) listener.onColumnSelected(column.label, detail.toString());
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

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private float sp(float value) {
        return android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,
                value, getResources().getDisplayMetrics());
    }
}
