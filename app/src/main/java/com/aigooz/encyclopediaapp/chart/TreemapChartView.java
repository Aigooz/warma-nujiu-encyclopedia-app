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
import android.view.ViewConfiguration;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 类型主题面积图。每个矩形的面积对应该类型的视频数，点击可高亮。
 */
public class TreemapChartView extends View {
    public interface OnItemSelectedListener {
        void onItemSelected(Item item, float percent);
    }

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
    private OnItemSelectedListener selectionListener;
    private final int touchSlop;
    private float downX;
    private float downY;
    private boolean dragging;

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
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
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

    public void setOnItemSelectedListener(OnItemSelectedListener listener) {
        this.selectionListener = listener;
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
        subTextPaint.setTextSize(sp(9.5f));
        for (Tile tile : tiles) {
            RectF rect = tile.rect;
            int gradientStart = ChartPalette.blend(
                    tile.item.color, android.graphics.Color.WHITE, 0.10f);
            int gradientEnd = ChartPalette.blend(
                    tile.item.color, android.graphics.Color.BLACK, 0.20f);
            int labelColor = ChartContrast.gradientTextColor(gradientStart, gradientEnd);
            textPaint.setColor(labelColor);
            subTextPaint.setColor(labelColor == android.graphics.Color.WHITE
                    ? 0xD9FFFFFF : 0xD9000000);
            fillPaint.setShader(new LinearGradient(rect.left, rect.top, rect.right, rect.bottom,
                    gradientStart,
                    gradientEnd,
                    Shader.TileMode.CLAMP));
            fillPaint.setAlpha(selected == null || selected == tile.item ? 255 : 156);
            float radius = Math.min(dp(5), Math.min(rect.width(), rect.height()) / 3f);
            canvas.drawRoundRect(rect, radius, radius, fillPaint);
            fillPaint.setShader(null);
            fillPaint.setAlpha(255);
            if (tile.item == selected) {
                RectF border = new RectF(rect);
                border.inset(dp(1), dp(1));
                canvas.drawRoundRect(border, radius, radius, outlinePaint);
            }
            float textLeft = rect.left + dp(7);
            float maxWidth = Math.max(0f, rect.width() - dp(14));
            float titleSize = 11f;
            textPaint.setTextSize(sp(titleSize));
            while (titleSize > 8.5f
                    && textPaint.measureText(tile.item.label) > maxWidth) {
                titleSize -= 0.5f;
                textPaint.setTextSize(sp(titleSize));
            }
            Paint.FontMetrics titleMetrics = textPaint.getFontMetrics();
            Paint.FontMetrics detailMetrics = subTextPaint.getFontMetrics();
            float titleHeight = titleMetrics.bottom - titleMetrics.top;
            float detailHeight = detailMetrics.bottom - detailMetrics.top;
            boolean showDetail = rect.height()
                    >= titleHeight + detailHeight + dp(12);
            String title = "";
            boolean showTitle = rect.height() >= titleHeight + dp(12);
            if (showTitle) {
                title = ellipsize(tile.item.label, maxWidth, textPaint);
                if (!title.isEmpty()) {
                    canvas.drawText(title, rect.left + dp(7),
                            rect.top + dp(6) - titleMetrics.top, textPaint);
                }
            }
            float percent = tile.item.value * 100f / Math.max(1f, total);
            String detail = Math.round(tile.item.value) + " 条 · "
                    + String.format(java.util.Locale.CHINA, "%.0f%%", percent);
            String shown = "";
            if (showDetail) {
                // 窄色块优先保留条数，宁可省略百分比，也不要留下“31 条 · …”。
                shown = subTextPaint.measureText(detail) <= maxWidth
                        ? detail
                        : Math.round(tile.item.value) + " 条";
                if (subTextPaint.measureText(shown) > maxWidth) {
                    shown = ellipsize(shown, maxWidth, subTextPaint);
                }
            }
            float detailTop = !title.isEmpty()
                    ? rect.top + dp(6) + titleHeight + dp(2)
                    : rect.top + dp(4);
            float baseline = detailTop - detailMetrics.top;
            if (!shown.isEmpty() && baseline + detailMetrics.descent
                    <= rect.bottom - dp(4)) {
                canvas.drawText(shown, textLeft, baseline, subTextPaint);
            }
        }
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
            selected = null;
            for (Tile tile : tiles) {
                if (tile.rect.contains(event.getX(), event.getY())) {
                    selected = tile.item;
                    break;
                }
            }
            if (selected == null) {
                setContentDescription("类型主题面积图，共 " + items.size() + " 个类型");
            } else {
                float percent = selected.value * 100f / Math.max(1f, total());
                setContentDescription(selected.label + "，" + Math.round(selected.value)
                        + " 条，占 " + Math.round(percent) + "%");
                if (selectionListener != null) {
                    selectionListener.onItemSelected(selected, percent);
                }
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

    private void rebuildTiles() {
        tiles.clear();
        if (items.isEmpty() || getWidth() <= 0 || getHeight() <= 0) return;
        RectF bounds = new RectF(getPaddingLeft() + dp(2), getPaddingTop() + dp(2),
                getWidth() - getPaddingRight() - dp(2),
                getHeight() - getPaddingBottom() - dp(2));
        // A squarified row can still make a low-percentage tail a narrow strip.
        // On a phone it is more useful to merge adjacent small themes into a
        // stable “其他” block than to render an unlabeled sliver. The merged
        // block keeps the same total area, so the treemap still represents all
        // videos rather than dropping the long tail.
        List<Item> drawItems = new ArrayList<>(items);
        while (drawItems.size() > 1) {
            layoutSquarified(bounds, tiles, drawItems);
            int unreadable = 0;
            for (int i = 0; i < drawItems.size(); i++) {
                Tile tile = findTile(drawItems.get(i));
                if (tile == null || !canShowTitle(tile)) {
                    unreadable++;
                }
            }
            if (unreadable <= 1) break;
            int keep = Math.max(1, drawItems.size() - 1);
            drawItems = mergeTail(drawItems, keep);
            tiles.clear();
        }
    }

    /**
     * Squarified treemap layout keeps tiles closer to square than the old
     * recursive half-splits. This matters on a phone because a sliver-shaped
     * tile can hold neither its name nor its percentage.
     */
    private void layoutSquarified(RectF inputBounds, List<Tile> output) {
        layoutSquarified(inputBounds, output, items);
    }

    private void layoutSquarified(RectF inputBounds, List<Tile> output,
                                  List<Item> source) {
        if (source.isEmpty() || inputBounds.width() <= 0f || inputBounds.height() <= 0f) {
            return;
        }
        float total = 0f;
        for (Item item : source) total += item.value;
        total = Math.max(1f, total);
        float scale = inputBounds.width() * inputBounds.height() / total;
        RectF bounds = new RectF(inputBounds);
        int cursor = 0;
        while (cursor < source.size()) {
            int rowEnd = cursor + 1;
            float rowWorst = worstRowRatio(cursor, rowEnd, bounds, scale, source);
            while (rowEnd < source.size()) {
                float candidateWorst = worstRowRatio(cursor, rowEnd + 1, bounds, scale, source);
                if (candidateWorst > rowWorst && rowEnd > cursor) break;
                rowWorst = candidateWorst;
                rowEnd++;
            }
            layoutRow(cursor, rowEnd, bounds, scale, output, source);
            cursor = rowEnd;
        }
    }

    private void layoutRow(int start, int end, RectF bounds, float scale,
                           List<Tile> output, List<Item> source) {
        float rowValue = 0f;
        for (int i = start; i < end; i++) rowValue += source.get(i).value;
        boolean horizontal = bounds.width() >= bounds.height();
        float rowArea = rowValue * scale;
        float depth = horizontal
                ? rowArea / Math.max(1f, bounds.width())
                : rowArea / Math.max(1f, bounds.height());
        depth = Math.min(depth, horizontal ? bounds.height() : bounds.width());
        float cursor = horizontal ? bounds.left : bounds.top;
        for (int i = start; i < end; i++) {
            float span = source.get(i).value * scale / Math.max(0.001f, depth);
            RectF cell = horizontal
                    ? new RectF(cursor, bounds.top, Math.min(bounds.right, cursor + span),
                    bounds.top + depth)
                    : new RectF(bounds.left, cursor, bounds.left + depth,
                    Math.min(bounds.bottom, cursor + span));
            cell.inset(dp(1.5f), dp(1.5f));
            if (cell.width() > 1f && cell.height() > 1f) {
                output.add(new Tile(source.get(i), cell));
            }
            cursor += span;
        }
        if (horizontal) bounds.top += depth;
        else bounds.left += depth;
    }

    private float worstRowRatio(int start, int end, RectF bounds, float scale,
                                List<Item> source) {
        float rowValue = 0f;
        for (int i = start; i < end; i++) rowValue += source.get(i).value;
        float side = Math.max(bounds.width(), bounds.height());
        float depth = rowValue * scale / Math.max(1f, side);
        if (depth <= 0f) return Float.MAX_VALUE;
        float worst = 1f;
        for (int i = start; i < end; i++) {
            float span = source.get(i).value * scale / depth;
            float ratio = Math.max(span / depth, depth / Math.max(0.001f, span));
            worst = Math.max(worst, ratio);
        }
        return worst;
    }

    private Tile findTile(Item item) {
        for (Tile tile : tiles) if (tile.item == item) return tile;
        return null;
    }

    private boolean canShowTitle(Tile tile) {
        textPaint.setTextSize(sp(11));
        float available = Math.max(0f, tile.rect.width() - dp(14));
        return tile.rect.height() >= textPaint.getFontMetrics().bottom
                - textPaint.getFontMetrics().top + dp(12)
                && available >= textPaint.measureText("…")
                && !ellipsize(tile.item.label, available, textPaint).isEmpty();
    }

    private List<Item> mergeTail(List<Item> source, int keep) {
        List<Item> merged = new ArrayList<>();
        float tail = 0f;
        int tailCount = 0;
        for (int i = 0; i < source.size(); i++) {
            Item item = source.get(i);
            if (i < keep) merged.add(item);
            else {
                tail += item.value;
                tailCount++;
            }
        }
        if (tailCount > 0) {
            merged.add(new Item("其他 " + tailCount + " 类", tail,
                    ChartPalette.color(getContext(), keep)));
        }
        return merged;
    }

    private float total() {
        float total = 0f;
        for (Item item : items) total += item.value;
        return total;
    }

    private String ellipsize(String text, float width, Paint paint) {
        if (text == null) return "";
        if (paint.measureText(text) <= width) return text;
        String ellipsis = "…";
        if (paint.measureText(ellipsis) > width) return "";
        while (text.length() > 1 && paint.measureText(text + ellipsis) > width) {
            text = text.substring(0, text.length() - 1);
        }
        return text + ellipsis;
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private float sp(float value) {
        return android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,
                value, getResources().getDisplayMetrics());
    }
}
