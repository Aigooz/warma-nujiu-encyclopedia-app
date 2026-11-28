package com.aigooz.encyclopediaapp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

/**
 * 数据洞察页签名式头部。
 *
 * 网页版用大面积渐变和网格构成数据驾驶舱的第一屏。Android 端不用位图模拟，
 * 而是直接画一层随尺寸变化的高饱和渐变与低对比网格，避免截图在高分屏上发虚。
 */
public class DashboardHeroView extends LinearLayout {
    private final Paint backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clipPath = new Path();
    private final RectF bounds = new RectF();
    private float radius;

    public DashboardHeroView(Context context) {
        this(context, null);
    }

    public DashboardHeroView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public DashboardHeroView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setWillNotDraw(false);
        setOrientation(VERTICAL);
        radius = getResources().getDimension(R.dimen.insight_hero_radius);
        gridPaint.setColor(0x14FFFFFF);
        gridPaint.setStrokeWidth(Math.max(1f, dp(0.6f)));
        edgePaint.setStyle(Paint.Style.STROKE);
        edgePaint.setStrokeWidth(Math.max(1f, dp(0.8f)));
        edgePaint.setColor(0x26FFFFFF);
        setClipToOutline(true);
        setOutlineProvider(new android.view.ViewOutlineProvider() {
            @Override public void getOutline(android.view.View view, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        bounds.set(0f, 0f, width, height);
        backgroundPaint.setShader(new LinearGradient(
                0f, 0f, width, height,
                new int[]{0xFF21173A, 0xFF263253, 0xFF103B42},
                new float[]{0f, 0.52f, 1f},
                Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        clipPath.reset();
        clipPath.addRoundRect(bounds, radius, radius, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clipPath);
        canvas.drawRect(bounds, backgroundPaint);

        float step = dp(28);
        for (float x = step; x < getWidth(); x += step) {
            canvas.drawLine(x, 0f, x, getHeight(), gridPaint);
        }
        for (float y = step; y < getHeight(); y += step) {
            canvas.drawLine(0f, y, getWidth(), y, gridPaint);
        }
        canvas.restore();
        canvas.drawRoundRect(bounds, radius, radius, edgePaint);
        super.onDraw(canvas);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}
