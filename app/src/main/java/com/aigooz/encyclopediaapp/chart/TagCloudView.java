package com.aigooz.encyclopediaapp.chart;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewConfiguration;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.aigooz.encyclopediaapp.R;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 可点选的标签云。
 *
 * 网页端用不同字号和色块营造“词云”，但直接把 Chip 塞进手机布局既占高度，
 * 又无法保证密度。这里按照标签权重从中心向外铺排胶囊，点击后回调检索关键词。
 */
public class TagCloudView extends View {
    public interface OnTagClickListener {
        void onTagClick(String tag);
    }

    private static class TagBox {
        final String label;
        final String shown;
        final int count;
        final RectF rect = new RectF();
        final float textSize;
        final int color;

        TagBox(String label, String shown, int count, float textSize, int color) {
            this.label = label;
            this.shown = shown;
            this.count = count;
            this.textSize = textSize;
            this.color = color;
        }
    }

    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<TagBox> boxes = new ArrayList<>();
    private final List<String> labels = new ArrayList<>();
    private final List<Integer> counts = new ArrayList<>();
    private OnTagClickListener listener;
    private int selected = -1;
    private int measuredWidth;
    private final int touchSlop;
    private float downX;
    private float downY;
    private boolean dragging;

    public TagCloudView(Context context) { this(context, null); }

    public TagCloudView(Context context, @Nullable AttributeSet attrs) { this(context, attrs, 0); }

    public TagCloudView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setClickable(true);
        fillPaint.setStyle(Paint.Style.FILL);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(dp(1));
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
    }

    public void setData(List<String> labels, List<Integer> counts) {
        this.labels.clear();
        this.counts.clear();
        if (labels != null) this.labels.addAll(labels);
        if (counts != null) this.counts.addAll(counts);
        selected = -1;
        requestLayout();
        invalidate();
    }

    public void setOnTagClickListener(OnTagClickListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        measuredWidth = width;
        requestLayoutFor(width);
        int desired = 160;
        if (!boxes.isEmpty()) {
            desired = (int) Math.ceil(boxes.get(boxes.size() - 1).rect.bottom + getPaddingBottom() + dp(6));
        }
        setMeasuredDimension(width, resolveSize(desired, heightMeasureSpec));
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        measuredWidth = width;
        requestLayoutFor(width);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (boxes.isEmpty()) {
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTextSize(sp(12));
            textPaint.setColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
            canvas.drawText("暂无标签数据", getWidth() / 2f, getHeight() / 2f, textPaint);
            return;
        }
        for (int i = 0; i < boxes.size(); i++) {
            TagBox box = boxes.get(i);
            int fill = withAlpha(box.color, i == selected ? 0x40 : 0x1F);
            fillPaint.setColor(fill);
            canvas.drawRoundRect(box.rect, box.rect.height() / 2f, box.rect.height() / 2f, fillPaint);
            borderPaint.setColor(withAlpha(box.color, i == selected ? 0xCC : 0x55));
            canvas.drawRoundRect(box.rect, box.rect.height() / 2f, box.rect.height() / 2f, borderPaint);
            textPaint.setTextSize(box.textSize);
            // 淡色底上的彩色小字在浅色主题中对比不足。颜色保留在底和边，
            // 文字统一使用页面前景色，保证所有 30 个标签都清晰可读。
            textPaint.setColor(ContextCompat.getColor(getContext(), R.color.text_primary));
            textPaint.setTextAlign(Paint.Align.CENTER);
            Paint.FontMetrics metrics = textPaint.getFontMetrics();
            float baseline = box.rect.centerY() - (metrics.ascent + metrics.descent) / 2f;
            canvas.drawText(box.shown, box.rect.centerX(), baseline, textPaint);
        }
    }

    @Override
    public boolean onTouchEvent(android.view.MotionEvent event) {
        switch (event.getActionMasked()) {
            case android.view.MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                dragging = false;
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(false);
                }
                return true;
            case android.view.MotionEvent.ACTION_MOVE:
                if (Math.abs(event.getX() - downX) > touchSlop
                        || Math.abs(event.getY() - downY) > touchSlop) {
                    dragging = true;
                    return false;
                }
                return true;
            case android.view.MotionEvent.ACTION_CANCEL:
                dragging = false;
                return true;
            case android.view.MotionEvent.ACTION_UP:
                if (dragging) {
                    dragging = false;
                    performClick();
                    return true;
                }
            selected = -1;
            for (int i = 0; i < boxes.size(); i++) {
                if (boxes.get(i).rect.contains(event.getX(), event.getY())) {
                    selected = i;
                    TagBox box = boxes.get(i);
                    setContentDescription(box.label + "，出现 " + box.count + " 次");
                    if (listener != null) listener.onTagClick(box.label);
                    break;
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

    private void requestLayoutFor(int width) {
        boxes.clear();
        if (width <= 0 || labels.isEmpty()) return;
        int count = Math.min(labels.size(), counts.size());
        if (count <= 0) return;
        int max = 1;
        for (int i = 0; i < count; i++) max = Math.max(max, counts.get(i));
        int min = 1;
        for (int i = 0; i < Math.min(count, 30); i++) min = Math.min(min, counts.get(i));
        int[] order = centerFirst(count);
        float gap = dp(5);
        float left = getPaddingLeft();
        float right = width - getPaddingRight();
        float top = getPaddingTop() + dp(2);
        float cursorX = left;
        float cursorY = top;
        float rowHeight = 0f;
        for (int rank = 0; rank < order.length; rank++) {
            int index = order[rank];
            String label = labels.get(index);
            int value = counts.get(index);
            if (label == null || label.trim().isEmpty()) continue;
            float weight = max == min ? 1f : (value - min) * 1f / (max - min);
            float textSize = sp(11.5f + Math.max(0f, Math.min(1f, weight)) * 5f);
            textPaint.setTextSize(textSize);
            float maxChipWidth = Math.max(dp(44), right - left);
            String countText = "  " + value;
            float countWidth = textPaint.measureText(countText);
            String shown = ellipsize(label, Math.max(dp(20), maxChipWidth - countWidth - dp(18)),
                    textPaint) + countText;
            float chipWidth = Math.min(maxChipWidth,
                    Math.max(dp(44), textPaint.measureText(shown) + dp(18)));
            float chipHeight = dp(27 + Math.max(0f, Math.min(1f, weight)) * 4f);
            if (cursorX + chipWidth > right && cursorX > left) {
                cursorX = left;
                cursorY += rowHeight + gap;
                rowHeight = 0f;
            }
            TagBox box = new TagBox(label, shown, value, textSize,
                    ChartPalette.color(getContext(), rank));
            box.rect.set(cursorX, cursorY, cursorX + chipWidth, cursorY + chipHeight);
            boxes.add(box);
            cursorX += chipWidth + gap;
            rowHeight = Math.max(rowHeight, chipHeight);
        }
    }

    /**
     * 中央先排权重高的词，让词云在窄屏上仍有视觉层次；每行仍按原始排名着色。
     */
    private int[] centerFirst(int count) {
        int[] order = new int[count];
        for (int i = 0; i < count; i++) order[i] = i;
        // 保持排名顺序，尺寸已经表达权重；这里显式返回以保留未来可调整的入口。
        return order;
    }

    private int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    /** 长标签保留完整点按值，绘制时按胶囊可用宽度截断，避免冲进相邻行。 */
    private String ellipsize(String text, float maxWidth, Paint paint) {
        if (text == null) return "";
        if (paint.measureText(text) <= maxWidth) return text;
        String result = text.trim();
        String ellipsis = "…";
        while (result.length() > 1
                && paint.measureText(result + ellipsis) > maxWidth) {
            result = result.substring(0, result.length() - 1);
        }
        return result + ellipsis;
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private float sp(float value) {
        return android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,
                value, getResources().getDisplayMetrics());
    }
}
