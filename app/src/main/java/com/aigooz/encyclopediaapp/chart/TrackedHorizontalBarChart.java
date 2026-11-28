package com.aigooz.encyclopediaapp.chart;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.aigooz.encyclopediaapp.R;
import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet;

/**
 * 横向条形图底轨。
 *
 * 网页端的横向条形图在彩色柱子下方有一层低对比轨道，空值也能看出图表结构。
 * MPAndroidChart 没有这个层，这里只补底轨，不改变数据与点击行为。
 */
public class TrackedHorizontalBarChart extends HorizontalBarChart {
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF track = new RectF();
    private float cornerRadius;

    public TrackedHorizontalBarChart(Context context) {
        this(context, null);
    }

    public TrackedHorizontalBarChart(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public TrackedHorizontalBarChart(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        trackPaint.setColor(ContextCompat.getColor(context, R.color.chart_track));
        cornerRadius = 7f * getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (mData == null) {
            super.onDraw(canvas);
            return;
        }
        drawTracks(canvas);
        super.onDraw(canvas);
    }

    private void drawTracks(Canvas canvas) {
        BarData data = mData;
        if (data.getDataSetCount() == 0 || mViewPortHandler == null) return;
        IBarDataSet set = data.getDataSetByIndex(0);
        if (set == null || set.getEntryCount() == 0) return;

        float contentLeft = mViewPortHandler.contentLeft();
        float contentRight = mViewPortHandler.contentRight();
        float rowHeight = mViewPortHandler.contentHeight() / Math.max(1, set.getEntryCount());
        float barHeight = Math.min(rowHeight * 0.68f, data.getBarWidth() * rowHeight);
        for (int i = 0; i < set.getEntryCount(); i++) {
            float centerY = mViewPortHandler.contentTop() + rowHeight * (i + 0.5f);
            track.set(contentLeft, centerY - barHeight / 2f,
                    contentRight, centerY + barHeight / 2f);
            canvas.drawRoundRect(track, cornerRadius, cornerRadius, trackPaint);
        }
    }
}
