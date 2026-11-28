package com.aigooz.encyclopediaapp.chart;

import android.content.Context;
import android.widget.TextView;

import com.aigooz.encyclopediaapp.R;
import com.aigooz.encyclopediaapp.UiUtils;
import com.github.mikephil.charting.charts.BarLineChartBase;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.components.MarkerView;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.interfaces.datasets.IDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;

/**
 * 图表选中态浮层。网页端依靠 hover 获得的信息，在手机端改由点按浮层呈现。
 */
public class InsightMarkerView extends MarkerView {
    private final Chart<?> chart;
    private final TextView title;
    private final TextView value;

    public InsightMarkerView(Context context, Chart<?> chart) {
        super(context, R.layout.view_insight_marker);
        this.chart = chart;
        title = findViewById(R.id.markerTitle);
        value = findViewById(R.id.markerValue);
        // 浮层脱离卡片层级后仍沿用主题文字色，避免深色模式下文字落到深色底上不可见。
        title.setTextColor(androidx.core.content.ContextCompat.getColor(context, R.color.text_primary));
        value.setTextColor(androidx.core.content.ContextCompat.getColor(context, R.color.text_primary));
        setElevation(dp(8));
    }

    @Override
    public void refreshContent(Entry entry, Highlight highlight) {
        String label = "";
        if (entry instanceof PieEntry) {
            label = ((PieEntry) entry).getLabel();
        } else if (chart instanceof BarLineChartBase<?>) {
            label = ((BarLineChartBase<?>) chart).getXAxis().getValueFormatter()
                    .getFormattedValue(entry.getX());
        }
        if (label == null || label.trim().isEmpty()) label = labelOf(chart, highlight);
        title.setText(label);
        value.setText(formatValue(entry));
        super.refreshContent(entry, highlight);
    }

    @Override
    public com.github.mikephil.charting.utils.MPPointF getOffset() {
        return com.github.mikephil.charting.utils.MPPointF.getInstance(
                -getWidth() / 2f, -getHeight() - dp(10));
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private String labelOf(Chart<?> chart, Highlight highlight) {
        try {
            IDataSet<?> set = chart.getData().getDataSetByIndex(highlight.getDataSetIndex());
            if (set != null && set.getLabel() != null && !set.getLabel().trim().isEmpty()) {
                return set.getLabel();
            }
        } catch (Exception ignored) {
            // 部分图表在无高亮或数据集切换过程中不暴露数据集，退回通用名称。
        }
        return "数据点";
    }

    private String formatValue(Entry entry) {
        if (chart instanceof BarLineChartBase<?>) {
            BarLineChartBase<?> lineChart = (BarLineChartBase<?>) chart;
            ValueFormatter formatter = lineChart.getAxisLeft().getValueFormatter();
            if (formatter != null) {
                return formatter.getAxisLabel(entry.getY(), lineChart.getAxisLeft());
            }
        }
        return UiUtils.number(getContext(), entry.getY());
    }
}
