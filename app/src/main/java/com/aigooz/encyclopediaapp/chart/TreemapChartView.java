package com.aigooz.encyclopediaapp.chart;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 类型主题面积图。每个矩形的面积对应该类型的视频数，点击可高亮。
 */
public class TreemapChartView extends View {
    public static class Item {
        public final String label;
        public final float value;
        public final int color;

        public Item(String label, float value, int color) {
            this.label = label;
            this.value = value;
            this.color = color;
        }
    }

    private static class Tile {
        final Item item;
        final RectF rect;

        Tile(Item item, RectF rect) {
            this.item = item;
            this.rect = rect;
        }
    }

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint subTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<Tile> tiles = new ArrayList<>();
    private final List<Item> items = new ArrayList<>();
    private Item selected;

    public TreemapChartView(Context context) {
        this(context, null);
    }

    public TreemapChartView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public TreemapChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        textPaint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        outlinePaint.setStyle(Paint.Style.STROKE);
        outlinePaint.setStrokeWidth(dp(2f));
        outlinePaint.setColor(android.graphics.Color.WHITE);
    }

    public void setData(List<Item> next) {
        items.clear();
        if (next != null) items.addAll(next);
        items.sort(Comparator.comparingDouble((Item item) -> item.value).reversed());
        selected = null;
        rebuildTiles();
        setContentDescription(items.isEmpty() ? "暂无类型面积数据"
                : "类型主题面积图，共 " + items.size() + " 个类型");
        invalidate();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        rebuildTiles();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (tiles.isEmpty()) {
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTextSize(sp(12));
            textPaint.setColor(ChartPalette.color(getContext(), 3));
            canvas.drawText("暂无类型面积数据", getWidth() / 2f, getHeight() / 2f, textPaint);
            return;
        }
        float total = total();
        textPaint.setTextAlign(Paint.Align.LEFT);
        textPaint.setTextSize(sp(11));
        subTextPaint.setTextSize(sp(9.5f));
        for (Tile tile : tiles) {
            RectF rect = tile.rect;
            int labelColor = readableTextColor(tile.item.color);
            textPaint.setColor(labelColor);
            subTextPaint.setColor(labelColor == android.graphics.Color.WHITE
                    ? 0xD9FFFFFF : 0xD9000000);
            fillPaint.setShader(new LinearGradient(rect.left, rect.top, rect.right, rect.bottom,
                    ChartPalette.blend(tile.item.color, android.graphics.Color.WHITE, 0.10f),
                    ChartPalette.blend(tile.item.color, android.graphics.Color.BLACK, 0.20f),
                    Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, dp(5), dp(5), fillPaint);
            fillPaint.setShader(null);
            if (tile.item == selected) {
                RectF border = new RectF(rect);
                border.inset(dp(1), dp(1));
                canvas.drawRoundRect(border, dp(5), dp(5), outlinePaint);
            }
            if (rect.width() > dp(46) && rect.height() > dp(38)) {
                String label = ellipsize(tile.item.label, rect.width() - dp(14), textPaint);
                canvas.drawText(label, rect.left + dp(7), rect.top + dp(17), textPaint);
                float percent = tile.item.value * 100f / Math.max(1f, total);
                String detail = Math.round(tile.item.value) + " 条 · "
                        + String.format(java.util.Locale.CHINA, "%.0f%%", percent);
                canvas.drawText(ellipsize(detail, rect.width() - dp(14), subTextPaint),
                        rect.left + dp(7), rect.top + dp(33), subTextPaint);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP) {
            selected = null;
            for (Tile tile : tiles) {
                if (tile.rect.contains(event.getX(), event.getY())) {
                    selected = tile.item;
                    break;
                }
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

    private void rebuildTiles() {
        tiles.clear();
        if (items.isEmpty() || getWidth() <= 0 || getHeight() <= 0) return;
        RectF bounds = new RectF(getPaddingLeft() + dp(2), getPaddingTop() + dp(2),
                getWidth() - getPaddingRight() - dp(2),
                getHeight() - getPaddingBottom() - dp(2));
        layoutItems(items, 0, items.size(), bounds, tiles);
    }

    private void layoutItems(List<Item> source, int start, int end, RectF bounds, List<Tile> output) {
        if (start >= end) return;
        if (end - start == 1) {
            RectF inset = new RectF(bounds);
            inset.inset(dp(1.5f), dp(1.5f));
            output.add(new Tile(source.get(start), inset));
            return;
        }
        float total = 0f;
        for (int i = start; i < end; i++) total += source.get(i).value;
        float half = total / 2f;
        float running = 0f;
        int split = start + 1;
        for (int i = start; i < end - 1; i++) {
            running += source.get(i).value;
            split = i + 1;
            if (running >= half) break;
        }
        float firstTotal = 0f;
        for (int i = start; i < split; i++) firstTotal += source.get(i).value;
        float ratio = firstTotal / Math.max(1f, total);
        boolean vertical = bounds.width() >= bounds.height();
        RectF first;
        RectF second;
        if (vertical) {
            float edge = bounds.left + bounds.width() * ratio;
            first = new RectF(bounds.left, bounds.top, edge, bounds.bottom);
            second = new RectF(edge, bounds.top, bounds.right, bounds.bottom);
        } else {
            float edge = bounds.top + bounds.height() * ratio;
            first = new RectF(bounds.left, bounds.top, bounds.right, edge);
            second = new RectF(bounds.left, edge, bounds.right, bounds.bottom);
        }
        layoutItems(source, start, split, first, output);
        layoutItems(source, split, end, second, output);
    }

    private float total() {
        float total = 0f;
        for (Item item : items) total += item.value;
        return total;
    }

    private String ellipsize(String text, float width, Paint paint) {
        if (paint.measureText(text) <= width) return text;
        String ellipsis = "…";
        while (text.length() > 1 && paint.measureText(text + ellipsis) > width) {
            text = text.substring(0, text.length() - 1);
        }
        return text + ellipsis;
    }

    private int readableTextColor(int color) {
        double luminance = relativeLuminance(color);
        double whiteContrast = 1.05 / (luminance + 0.05);
        double blackContrast = (luminance + 0.05) / 0.05;
        return whiteContrast >= blackContrast ? android.graphics.Color.WHITE : android.graphics.Color.BLACK;
    }

    private double relativeLuminance(int color) {
        double red = linear(android.graphics.Color.red(color) / 255d);
        double green = linear(android.graphics.Color.green(color) / 255d);
        double blue = linear(android.graphics.Color.blue(color) / 255d);
        return 0.2126 * red + 0.7152 * green + 0.0722 * blue;
    }

    private double linear(double channel) {
        return channel <= 0.03928 ? channel / 12.92 : Math.pow((channel + 0.055) / 1.055, 2.4);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private float sp(float value) {
        return android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,
                value, getResources().getDisplayMetrics());
    }
}
