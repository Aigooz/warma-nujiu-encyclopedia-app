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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 通用热力网格。
 *
 * 手机端不能直接把网页端的 24 列矩阵或 52 周日历压进卡片：格子会小于触控区，
 * 标签也会全部重叠。这里把热力图做成可横向浏览、可点按查看的自绘组件。
 */
public class HeatmapView extends View {

    /** 单个格子：行、列、数值、以及可选的悬浮标签。 */
    public static class Cell {
        public final int row;
        public final int column;
        public final float value;
        public final String label;

        public Cell(int row, int column, float value, String label) {
            this.row = row;
            this.column = column;
            this.value = value;
            this.label = label;
        }
    }

    public interface OnCellSelectedListener {
        void onCellSelected(Cell cell, String rowLabel, String columnLabel);
    }

    private final Paint cellPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint selectedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private List<Cell> cells = new ArrayList<>();
    private String[] rowLabels = new String[0];
    private String[] columnLabels = new String[0];
    private boolean[] columnLabelVisible = new boolean[0];
    private float maxValue = 1f;
    private float minValue = 0f;
    private int emptyColor = 0xFF232A30;
    private int lowColor = 0xFF7C5CFF;
    private int highColor = 0xFFFF6B8A;
    private int textColor = 0xFF9AA7B8;
    private boolean showValues = false;
    private boolean drawEmptyCells = true;
    private boolean horizontalScrollMode = false;
    private boolean showLegend = true;
    private int rowLabelWidth;
    private boolean rowLabelWidthExplicit;
    private float scrollX;
    private int selectedIndex = -1;
    private OnCellSelectedListener listener;
    private float downX;
    private float downY;
    private float scrollAtDown;
    private boolean horizontalGesture;
    private boolean dragging;
    private int touchSlop;

    public HeatmapView(Context context) { this(context, null); }

    public HeatmapView(Context context, @Nullable AttributeSet attrs) { super(context, attrs); init(); }

    public HeatmapView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setClickable(true);
        labelPaint.setTextSize(sp(10f));
        labelPaint.setColor(Color.WHITE);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        axisPaint.setTextSize(sp(10f));
        axisPaint.setColor(textColor);
        axisPaint.setTextAlign(Paint.Align.RIGHT);
        hintPaint.setTextSize(sp(9f));
        hintPaint.setColor(textColor);
        hintPaint.setTextAlign(Paint.Align.RIGHT);
        selectedPaint.setStyle(Paint.Style.STROKE);
        selectedPaint.setStrokeWidth(dp(2f));
        selectedPaint.setColor(textColor);
        emptyPaint.setStyle(Paint.Style.FILL);
        rowLabelWidth = (int) dp(46);
        touchSlop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
        setContentDescription("热力矩阵，可点按格子查看详情");
    }

    @Override
    public void onConfigurationChanged(android.content.res.Configuration configuration) {
        super.onConfigurationChanged(configuration);
        labelPaint.setTextSize(sp(10f));
        axisPaint.setTextSize(sp(10f));
        hintPaint.setTextSize(sp(9f));
        if (!rowLabelWidthExplicit) {
            rowLabelWidth = Math.max((int) dp(46), naturalRowLabelWidth());
        }
        requestLayout();
        invalidate();
    }

    public void setData(List<Cell> cells, String[] rowLabels, String[] columnLabels) {
        setData(cells, rowLabels, columnLabels, null);
    }

    public void setData(List<Cell> cells, String[] rowLabels, String[] columnLabels,
                        boolean[] columnLabelVisible) {
        this.cells = cells == null ? new ArrayList<>() : cells;
        this.rowLabels = rowLabels == null ? new String[0] : rowLabels;
        this.columnLabels = columnLabels == null ? new String[0] : columnLabels;
        this.columnLabelVisible = columnLabelVisible == null ? new boolean[0] : columnLabelVisible;
        selectedIndex = -1;
        if (!horizontalScrollMode) scrollX = 0f;
        maxValue = 1f;
        minValue = 0f;
        for (Cell cell : this.cells) maxValue = Math.max(maxValue, cell.value);
        requestLayout();
        invalidate();
    }

    public void setColors(int empty, int low, int high, int text) {
        this.emptyColor = empty;
        this.lowColor = low;
        this.highColor = high;
        this.textColor = text;
        axisPaint.setColor(text);
        hintPaint.setColor(text);
        selectedPaint.setColor(text);
        invalidate();
    }

    public void setShowValues(boolean show) {
        this.showValues = show;
        invalidate();
    }

    public void setDrawEmptyCells(boolean draw) {
        this.drawEmptyCells = draw;
        invalidate();
    }

    public void setShowLegend(boolean show) {
        this.showLegend = show;
        requestLayout();
        invalidate();
    }

    /**
     * 横向浏览模式给稠密图使用。日期、小时轴保持完整，不再为了塞进一屏而藏掉大部分标签。
     */
    public void setHorizontalScrollMode(boolean enabled) {
        this.horizontalScrollMode = enabled;
        this.scrollX = 0f;
        requestLayout();
        invalidate();
    }

    public void setRowLabelWidthDp(float dp) {
        this.rowLabelWidth = (int) dp(dp);
        this.rowLabelWidthExplicit = true;
        requestLayout();
        invalidate();
    }

    public void setOnCellSelectedListener(OnCellSelectedListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (!rowLabelWidthExplicit) {
            rowLabelWidth = Math.max((int) dp(46), naturalRowLabelWidth());
        }
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int rows = Math.max(1, rowLabels.length);
        float cellHeight = rows <= 7 ? dp(30f) : rows <= 10 ? dp(24f) : dp(20f);
        float contentHeight = cellHeight * rows + dp(22)
                + footerHeight() + getPaddingTop() + getPaddingBottom();
        int desired = (int) Math.max(dp(showLegend ? 150 : 120),
                Math.min(contentHeight, dp(430)));
        setMeasuredDimension(width, resolveSize(desired, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (cells.isEmpty() || rowLabels.length == 0 || columnLabels.length == 0) {
            axisPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("暂无数据", getWidth() / 2f, getHeight() / 2f, axisPaint);
            axisPaint.setTextAlign(Paint.Align.RIGHT);
            return;
        }

        int rows = rowLabels.length;
        int columns = columnLabels.length;
        float gridLeft = getPaddingLeft() + rowLabelWidth;
        float gridRight = getWidth() - getPaddingRight() - dp(6);
        float gridTop = getPaddingTop() + dp(20);
        float gridBottom = getHeight() - getPaddingBottom() - dp(4) - footerHeight();
        if (gridRight - gridLeft < dp(20) || gridBottom - gridTop < dp(20)) return;

        float cellWidth = cellWidthFor(gridRight - gridLeft, columns);
        float cellHeight = Math.min(dp(30), (gridBottom - gridTop) / rows);
        scrollX = Math.max(0f, Math.min(scrollX, maxScroll(gridRight - gridLeft, cellWidth)));

        canvas.save();
        canvas.clipRect(gridLeft, gridTop - dp(18), gridRight, gridBottom + dp(1));

        // 列标签：完整显示可见列；结尾半格也保留日期/小时信息。
        axisPaint.setTextAlign(Paint.Align.CENTER);
        for (int c = 0; c < columns; c++) {
            boolean visibleLabel = columnLabelVisible.length == 0 || columnLabelVisible[c];
            if (!visibleLabel) continue;
            float x = gridLeft + cellWidth * (c + 0.5f) - scrollX;
            if (x < gridLeft - cellWidth || x > gridRight + cellWidth) continue;
            canvas.drawText(columnLabels[c], x, gridTop - dp(6), axisPaint);
        }

        float inset = Math.min(dp(1.5f), Math.min(cellWidth, cellHeight) * 0.14f);
        float radius = Math.min(dp(3f), Math.min(cellWidth, cellHeight) * 0.3f);

        if (drawEmptyCells) {
            cellPaint.setColor(emptyColor);
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < columns; c++) {
                    float left = gridLeft + cellWidth * c + inset - scrollX;
                    float top = gridTop + cellHeight * r + inset;
                    float right = left + cellWidth - inset * 2f;
                    float bottom = top + cellHeight - inset * 2f;
                    if (right < gridLeft || left > gridRight) continue;
                    rect.set(left, top, right, bottom);
                    canvas.drawRoundRect(rect, radius, radius, cellPaint);
                }
            }
        }

        for (int i = 0; i < cells.size(); i++) {
            Cell cell = cells.get(i);
            if (cell.row < 0 || cell.row >= rows || cell.column < 0 || cell.column >= columns) continue;
            float left = gridLeft + cellWidth * cell.column + inset - scrollX;
            float top = gridTop + cellHeight * cell.row + inset;
            float right = left + cellWidth - inset * 2f;
            float bottom = top + cellHeight - inset * 2f;
            if (right < gridLeft || left > gridRight) continue;
            rect.set(left, top, right, bottom);
            cellPaint.setColor(colorFor(cell.value));
            canvas.drawRoundRect(rect, radius, radius, cellPaint);
            if (showValues && cell.label != null && cellWidth >= dp(20) && cellHeight >= dp(16)
                    && labelPaint.measureText(cell.label) <= rect.width() - dp(2)) {
                labelPaint.setColor(ChartContrast.textColor(cellPaint.getColor()));
                canvas.drawText(cell.label, rect.centerX(),
                        rect.centerY() + labelPaint.getTextSize() / 3f, labelPaint);
            }
            if (i == selectedIndex) {
                RectF border = new RectF(rect);
                border.inset(1f, 1f);
                canvas.drawRoundRect(border, radius, radius, selectedPaint);
            }
        }
        canvas.restore();

        axisPaint.setTextAlign(Paint.Align.RIGHT);
        for (int r = 0; r < rows; r++) {
            float y = gridTop + cellHeight * (r + 0.5f) + axisPaint.getTextSize() / 3f;
            canvas.drawText(fitText(rowLabels[r], rowLabelWidth - dp(8), axisPaint),
                    gridLeft - dp(6), y, axisPaint);
        }

        float footerTop = getHeight() - getPaddingBottom() - footerHeight() + dp(3);
        if (showLegend) {
            drawLegend(canvas, gridLeft, footerTop,
                    getWidth() - gridLeft - getPaddingRight()
                            - (horizontalScrollMode && maxScroll() > 0f ? dp(82) : dp(8)));
        }
        if (horizontalScrollMode && maxScroll() > 0f) {
            hintPaint.setTextAlign(Paint.Align.RIGHT);
            hintPaint.setTextSize(sp(8.5f));
            canvas.drawText("左右滑动查看 ›", gridRight, footerTop + dp(13), hintPaint);
        } else {
            hintPaint.setTextAlign(Paint.Align.RIGHT);
            hintPaint.setTextSize(sp(8.5f));
            canvas.drawText("点按格子查看详情", gridRight, footerTop + dp(13), hintPaint);
        }
    }

    private void drawLegend(Canvas canvas, float left, float top, float available) {
        float width = Math.min(dp(92), available);
        if (width < dp(40)) return;
        float segment = width / 4f;
        float height = dp(5);
        for (int i = 0; i < 4; i++) {
            emptyPaint.setColor(blend(lowColor, highColor, i / 3f));
            rect.set(left + segment * i, top, left + segment * (i + 1) - dp(1),
                    top + height);
            canvas.drawRoundRect(rect, dp(2), dp(2), emptyPaint);
        }
        hintPaint.setTextAlign(Paint.Align.LEFT);
        hintPaint.setTextSize(sp(8f));
        canvas.drawText("低", left, top + dp(15), hintPaint);
        canvas.drawText("高", left + width - hintPaint.measureText("高"),
                top + dp(15), hintPaint);
        hintPaint.setColor(textColor);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                scrollAtDown = scrollX;
                horizontalGesture = false;
                dragging = false;
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                return true;
            case MotionEvent.ACTION_MOVE:
                float dx = Math.abs(event.getX() - downX);
                float dy = Math.abs(event.getY() - downY);
                if (!dragging && Math.max(dx, dy) > touchSlop) {
                    dragging = true;
                    horizontalGesture = horizontalScrollMode && maxScroll() > 0f
                            && dx > dy * 1.15f;
                    if (getParent() != null) {
                        getParent().requestDisallowInterceptTouchEvent(horizontalGesture);
                    }
                }
                if (horizontalGesture) {
                    scrollX = Math.max(0f, Math.min(
                            scrollAtDown + downX - event.getX(), maxScroll()));
                    invalidate();
                    return true;
                }
                return false;
            case MotionEvent.ACTION_UP:
                boolean tapped = !dragging && !horizontalGesture;
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                if (tapped) selectAt(event.getX(), event.getY());
                dragging = false;
                horizontalGesture = false;
                return true;
            case MotionEvent.ACTION_CANCEL:
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                dragging = false;
                horizontalGesture = false;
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

    private void selectAt(float x, float y) {
        int rows = rowLabels.length;
        int columns = columnLabels.length;
        if (rows == 0 || columns == 0) return;
        float gridLeft = getPaddingLeft() + rowLabelWidth;
        float gridRight = getWidth() - getPaddingRight() - dp(6);
        float gridTop = getPaddingTop() + dp(20);
        float gridBottom = getHeight() - getPaddingBottom() - dp(4) - footerHeight();
        if (x < gridLeft || x > gridRight || y < gridTop || y > gridBottom) return;
        float cellWidth = cellWidthFor(gridRight - gridLeft, columns);
        float cellHeight = Math.min(dp(30), (gridBottom - gridTop) / rows);
        int column = (int) ((x - gridLeft + scrollX) / cellWidth);
        int row = (int) ((y - gridTop) / cellHeight);
        if (row < 0 || row >= rows || column < 0 || column >= columns) return;
        selectedIndex = -1;
        Cell selected = null;
        for (int i = 0; i < cells.size(); i++) {
            Cell cell = cells.get(i);
            if (cell.row == row && cell.column == column) {
                selected = cell;
                selectedIndex = i;
                break;
            }
        }
        if (selected == null) selected = new Cell(row, column, 0f, "0");
        if (listener != null) {
            listener.onCellSelected(selected,
                    row < rowLabels.length ? rowLabels[row] : "",
                    column < columnLabels.length ? columnLabels[column] : "");
        }
        setContentDescription(rowLabels[row] + "，" + columnLabels[column] + "，"
                + String.format(Locale.CHINA, "%.0f", selected.value));
        invalidate();
        performClick();
    }

    private float maxScroll() {
        if (!horizontalScrollMode) return 0f;
        int columns = Math.max(1, columnLabels.length);
        float gridWidth = Math.max(1f, getWidth() - getPaddingLeft() - getPaddingRight()
                - rowLabelWidth - dp(6));
        float cellWidth = cellWidthFor(gridWidth, columns);
        return maxScroll(gridWidth, cellWidth);
    }

    private float maxScroll(float gridWidth, float cellWidth) {
        return Math.max(0f, cellWidth * columnLabels.length - gridWidth);
    }

    /**
     * 稀疏矩阵铺满可用宽度；24 小时、53 周这类稠密矩阵使用稳定的最小格子宽度，
     * 由组件自身横向滚动，行标签保持固定，避免网页端桌面画布被硬压进手机。
     */
    private float cellWidthFor(float gridWidth, int columns) {
        if (columns <= 0) return dp(16f);
        float fit = gridWidth / columns;
        if (!horizontalScrollMode) return Math.max(dp(10f), fit);
        float labelWidth = 0f;
        for (int i = 0; i < Math.min(columns, columnLabels.length); i++) {
            if (columnLabelVisible.length > 0 && !columnLabelVisible[i]) continue;
            labelWidth = Math.max(labelWidth, axisPaint.measureText(columnLabels[i]));
        }
        float minimum = Math.max(dp(16f), labelWidth + dp(5f));
        return Math.max(minimum, Math.min(dp(30f), fit));
    }

    /** 行标签使用独立留白，依据实际字体测量而不是固定 46dp。 */
    private int naturalRowLabelWidth() {
        float measured = 0f;
        for (String label : rowLabels) {
            if (label != null) measured = Math.max(measured, axisPaint.measureText(label));
        }
        return Math.round(Math.min(dp(110f), measured + dp(14f)));
    }

    private String fitText(String text, float maxWidth, Paint paint) {
        if (text == null) return "";
        if (paint.measureText(text) <= maxWidth) return text;
        String ellipsis = "…";
        if (paint.measureText(ellipsis) > maxWidth) return "";
        while (text.length() > 1 && paint.measureText(text + ellipsis) > maxWidth) {
            text = text.substring(0, text.length() - 1);
        }
        return text + ellipsis;
    }

    private float footerHeight() {
        if (showLegend && horizontalScrollMode) return dp(34f);
        if (showLegend) return dp(29f);
        return horizontalScrollMode ? dp(18f) : 0f;
    }

    /** 数值 → 颜色：0 用底色，其余在线性插值到最高值。 */
    private int colorFor(float value) {
        if (value <= 0f) return emptyColor;
        float ratio = maxValue <= minValue ? 1f : (value - minValue) / (maxValue - minValue);
        ratio = Math.max(0.12f, Math.min(1f, ratio));
        return blend(lowColor, highColor, ratio);
    }

    private static int blend(int from, int to, float ratio) {
        return Color.argb(
                Color.alpha(from),
                (int) (Color.red(from) + (Color.red(to) - Color.red(from)) * ratio),
                (int) (Color.green(from) + (Color.green(to) - Color.green(from)) * ratio),
                (int) (Color.blue(from) + (Color.blue(to) - Color.blue(from)) * ratio));
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private float sp(float value) {
        return android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,
                value, getResources().getDisplayMetrics());
    }

    public void applyThemeColors(int empty, int low, int high, int text) {
        setColors(empty, low, high, text);
        invalidate();
    }
}
