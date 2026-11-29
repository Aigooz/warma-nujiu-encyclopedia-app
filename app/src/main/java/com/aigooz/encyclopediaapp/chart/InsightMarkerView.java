package com.aigooz.encyclopediaapp.chart;

import android.content.Context;
import android.widget.TextView;

import com.aigooz.encyclopediaapp.R;
import com.aigooz.encyclopediaapp.UiUtils;
import com.github.mikephil.charting.charts.BarLineChartBase;
import com.github.mikephil.charting.charts.Chart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.MarkerView;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.interfaces.datasets.IBarLineScatterCandleBubbleDataSet;
import com.github.mikephil.charting.interfaces.datasets.IDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.Locale;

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
        value.setText(formatValue(entry, highlight));
        // 父类负责重新测量 Marker；图表不会把它当作普通子 View 排版。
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

    private String formatValue(Entry entry, Highlight highlight) {
        if (entry instanceof PieEntry && chart instanceof PieChart) {
            PieData data = ((PieChart) chart).getData();
            float total = data == null ? 0f : data.getYValueSum();
            float percent = total <= 0f ? 0f : entry.getY() * 100f / total;
            return UiUtils.number(getContext(), entry.getY()) + " · "
                    + String.format(Locale.CHINA, "%.1f%%", percent);
        }
        if (chart instanceof BarLineChartBase<?>) {
            BarLineChartBase<?> lineChart = (BarLineChartBase<?>) chart;
            YAxis axis = lineChart.getAxisLeft();
            try {
                IDataSet<?> set = lineChart.getData()
                        .getDataSetByIndex(highlight.getDataSetIndex());
                if (set instanceof IBarLineScatterCandleBubbleDataSet<?>) {
                    YAxis.AxisDependency dependency =
                            ((IBarLineScatterCandleBubbleDataSet<?>) set).getAxisDependency();
                    if (dependency == YAxis.AxisDependency.RIGHT) axis = lineChart.getAxisRight();
                }
            } catch (Exception ignored) {
                // 组合数据在切换时可能短暂没有当前数据集，沿用左轴格式。
            }
            ValueFormatter formatter = axis.getValueFormatter();
            // 百分比、字幕量等图表单位不同，优先使用数据集自己的格式。
            try {
                IDataSet<?> set = lineChart.getData()
                        .getDataSetByIndex(highlight.getDataSetIndex());
                ValueFormatter setFormatter = set == null ? null : set.getValueFormatter();
                if (setFormatter != null) {
                    String formatted = setFormatter.getFormattedValue(entry.getY());
                    if (formatted != null && !formatted.trim().isEmpty()) return formatted;
                }
            } catch (Exception ignored) {
                // 数据切换期间可能暂时没有当前数据集，继续退回坐标轴格式。
            }
            if (formatter != null) return formatter.getAxisLabel(entry.getY(), axis);
        }
        return UiUtils.number(getContext(), entry.getY());
    }
}
