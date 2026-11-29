package com.aigooz.encyclopediaapp;

import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.CombinedChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.charts.ScatterChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.CombinedData;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.data.RadarData;
import com.github.mikephil.charting.data.RadarDataSet;
import com.github.mikephil.charting.data.RadarEntry;
import com.github.mikephil.charting.data.ScatterData;
import com.github.mikephil.charting.data.ScatterDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import com.aigooz.encyclopediaapp.chart.ChartPalette;
import com.aigooz.encyclopediaapp.chart.ChartStyler;
import com.aigooz.encyclopediaapp.chart.ChromogramView;
import com.aigooz.encyclopediaapp.chart.FlowChartView;
import com.aigooz.encyclopediaapp.chart.KeywordNetworkView;
import com.aigooz.encyclopediaapp.chart.SunburstChartView;
import com.aigooz.encyclopediaapp.chart.TagCloudView;
import com.aigooz.encyclopediaapp.chart.TreemapChartView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;

public class RankingsFragment extends Fragment implements DataRepository.Listener {
    private ChipGroup metricChips;
    private com.github.mikephil.charting.charts.HorizontalBarChart rankChart;
    private RecyclerView rankList;
    private RankingAdapter rankAdapter;
    private LinearLayout insightContainer;
    private CombinedChart annualChart;
    private BarChart clockChart;
    private BarChart weekdayChart;
    private BarChart monthChart;
    private com.github.mikephil.charting.charts.HorizontalBarChart gapChart;
    private BarChart durationChart;
    private PieChart sourceChart;
    private LinearLayout sourceLegend;
    private com.aigooz.encyclopediaapp.chart.HeatmapView pubWeekdayHeatmap;
    private com.aigooz.encyclopediaapp.chart.HeatmapView calendarHeatmap;
    private PieChart honorChart;
    private LinearLayout honorLegend;
    private LinearLayout honorTimeline;
    private ScatterChart clusterChart;
    private TagCloudView tagCloud;
    private KeywordNetworkView keywordNetwork;
    private com.github.mikephil.charting.charts.LineChart keywordYearChart;
    private LinearLayout keywordYearLegend;
    private com.aigooz.encyclopediaapp.chart.HeatmapView tagMatrixHeatmap;
    private LinearLayout tagAffinityContainer;
    private View sectionHeat;
    private PieChart engageChart;
    private LinearLayout engageLegend;
    private BarChart yearViewsChart;
    private com.github.mikephil.charting.charts.HorizontalBarChart typeViewsChart;
    private ScatterChart engageScatterChart;
    private com.github.mikephil.charting.charts.HorizontalBarChart structureChart;
    private com.github.mikephil.charting.charts.LineChart cumulativeChart;
    private com.github.mikephil.charting.charts.RadarChart radarChart;
    private LinearLayout radarLegend;
    private SunburstChartView sunburstChart;
    private TreemapChartView treemapChart;
    private FlowChartView flowChart;
    private TextView sunburstSelection;
    private TextView treemapSelection;
    private TextView flowSelection;
    private TextView heroDataStatus;
    private TextView heroVideoCount;
    private TextView heroViewCount;
    private TextView heroLinesCount;
    private TextView insightSelection;
    private View sectionWeibo;
    private View sectionOverview;
    private LinearLayout overviewCards;
    private MaterialButtonToggleGroup sectionChipsTop;
    private MaterialButtonToggleGroup sectionChipsBottom;
    private LinearLayout rhythmExtraCards;
    private LinearLayout tagExtraCards;
    private LinearLayout heatExtraCards;
    private LinearLayout deepExtraCards;
    private TextView weiboSummary;
    private LinearLayout weiboList;
    private Spinner similarSource;
    private LinearLayout similarList;
    private LinearLayout syncSummaryGrid;
    private LinearLayout syncAccountList;
    private View sectionGallery;
    private RecyclerView coverGallery;
    private CoverGalleryAdapter coverGalleryAdapter;
    private Spinner galleryAccount;
    private Spinner galleryYear;
    private TextView galleryCount;
    private com.google.android.material.button.MaterialButton galleryMore;
    private View sectionRanking;
    private View sectionRhythm;
    private View sectionTags;
    private View sectionDeep;
    private com.github.mikephil.charting.charts.HorizontalBarChart accountChart;
    private com.github.mikephil.charting.charts.HorizontalBarChart typeChart;
    private BarChart danmakuChart;
    private com.github.mikephil.charting.charts.HorizontalBarChart gapRankChart;
    private com.github.mikephil.charting.charts.HorizontalBarChart typeGapChart;
    private ChromogramView typeStackChart;
    private String metric = "view";
    private String section = "overview";
    private String selectedSimilar = "";
    private static final String[][] TITLE_KEYWORD_RULES = {
            {"Warma", "warma|沃玛|箱眠"}, {"怒九", "怒九"}, {"杂菌", "杂菌"},
            {"合作视频", "杂菌|箱眠|怒九|四迹|冷鱼"}, {"直播录像", "直播录像"},
            {"游戏实况", "实况|游戏|试玩"}, {"爆炸电台", "爆炸电台"},
            {"爆米花电台", "爆米花电台"}, {"电台", "电台"}, {"翻唱", "翻唱|合唱|唱歌"},
            {"配音", "配音|中文配音"}, {"手书", "手书"}, {"小剧场", "小剧场"},
            {"绘画", "画画|绘画|手绘"}, {"自制游戏", "自制游戏|游戏介绍"},
            {"星露谷物语", "星露谷"}, {"Splatoon", "splatoon"}, {"塞尔达", "塞尔达|旷野之息"},
            {"Undertale", "undertale"}, {"Celeste", "celeste"}, {"奥里", "奥里"},
            {"双影奇境", "双影奇境"}, {"双人实况", "双影奇境|双人"},
            {"恐怖游戏", "恐怖"}, {"恋爱", "恋爱|情侣|告白"},
            {"生活日常", "日常|生活|做饭|种田|旅行|老家"}, {"鬼畜", "鬼畜"},
            {"动森", "动物森|岛上"}, {"Subnautica", "subnautica|异星水域"},
            {"Minecraft", "minecraft|我的世界"}, {"Party", "party|派对"},
            {"音乐游戏", "音游|音乐游戏"}
    };
    private final Map<String, TextView> cardMetrics = new HashMap<>();
    private DataModels.Dataset renderedDataset;
    private List<DataModels.Video> gallerySource = new ArrayList<>();
    private List<DataModels.Video> galleryFiltered = new ArrayList<>();
    private int galleryShown = 36;
    private boolean renderPending;
    private boolean syncingSectionTabs;
    private static final int GALLERY_PAGE_SIZE = 36;

    @Override public void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        if (state != null) {
            metric = state.getString("metric", "view"); section = state.getString("section", "overview");
            selectedSimilar = state.getString("similar", "");
        }
    }

    @Override public void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("metric", metric); state.putString("section", section); state.putString("similar", selectedSimilar);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_rankings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindViews(view);
        bindCardHeaders(view);
        rankList.setLayoutManager(new LinearLayoutManager(requireContext()));
        rankList.setNestedScrollingEnabled(false);
        coverGallery.setLayoutManager(new GridLayoutManager(requireContext(),
                getResources().getInteger(R.integer.cover_gallery_columns)));
        coverGallery.setNestedScrollingEnabled(false);
        coverGallery.setHasFixedSize(false);
        setupRankChart();
        setupCharts();
        setupSimilarSpinner();
        setupGallery();
        setupMetricChips();
        setupSections();
        setupGeneratedViews();
        DataRepository.get().addListener(this);
        render();
    }

    private void bindViews(View view) {
        metricChips = view.findViewById(R.id.metricChips);
        rankChart = view.findViewById(R.id.rankChart);
        rankList = view.findViewById(R.id.rankList);
        insightContainer = view.findViewById(R.id.insightContainer);
        annualChart = view.findViewById(R.id.annualChart);
        clockChart = view.findViewById(R.id.clockChart);
        weekdayChart = view.findViewById(R.id.weekdayChart);
        monthChart = view.findViewById(R.id.monthChart);
        gapChart = view.findViewById(R.id.gapChart);
        durationChart = view.findViewById(R.id.durationChart);
        sourceChart = view.findViewById(R.id.sourceChart);
        sourceLegend = view.findViewById(R.id.sourceLegend);
        pubWeekdayHeatmap = view.findViewById(R.id.pubWeekdayHeatmap);
        calendarHeatmap = view.findViewById(R.id.calendarHeatmap);
        honorChart = view.findViewById(R.id.honorChart);
        honorLegend = view.findViewById(R.id.honorLegend);
        honorTimeline = view.findViewById(R.id.honorTimeline);
        clusterChart = view.findViewById(R.id.clusterChart);
        tagCloud = view.findViewById(R.id.tagCloud);
        tagMatrixHeatmap = view.findViewById(R.id.tagMatrixHeatmap);
        tagAffinityContainer = view.findViewById(R.id.tagAffinityContainer);
        similarSource = view.findViewById(R.id.similarSource);
        similarList = view.findViewById(R.id.similarList);
        syncSummaryGrid = view.findViewById(R.id.syncSummaryGrid);
        syncAccountList = view.findViewById(R.id.syncAccountList);
        sectionGallery = view.findViewById(R.id.sectionGallery);
        coverGallery = view.findViewById(R.id.coverGallery);
        galleryAccount = view.findViewById(R.id.galleryAccount);
        galleryYear = view.findViewById(R.id.galleryYear);
        galleryCount = view.findViewById(R.id.galleryCount);
        galleryMore = view.findViewById(R.id.galleryMore);
        sectionOverview = view.findViewById(R.id.sectionOverview);
        overviewCards = view.findViewById(R.id.overviewCards);
        sectionChipsTop = view.findViewById(R.id.sectionChipsTop);
        sectionChipsBottom = view.findViewById(R.id.sectionChipsBottom);
        sectionRanking = view.findViewById(R.id.sectionRanking);
        sectionRhythm = view.findViewById(R.id.sectionRhythm);
        sectionTags = view.findViewById(R.id.sectionTags);
        sectionHeat = view.findViewById(R.id.sectionHeat);
        sectionDeep = view.findViewById(R.id.sectionDeep);
        rhythmExtraCards = view.findViewById(R.id.rhythmExtraCards);
        tagExtraCards = view.findViewById(R.id.tagExtraCards);
        heatExtraCards = view.findViewById(R.id.heatExtraCards);
        deepExtraCards = view.findViewById(R.id.deepExtraCards);
        engageChart = view.findViewById(R.id.engageChart);
        engageLegend = view.findViewById(R.id.engageLegend);
        yearViewsChart = view.findViewById(R.id.yearViewsChart);
        typeViewsChart = view.findViewById(R.id.typeViewsChart);
        engageScatterChart = view.findViewById(R.id.engageScatterChart);
        structureChart = view.findViewById(R.id.structureChart);
        cumulativeChart = view.findViewById(R.id.cumulativeChart);
        radarChart = view.findViewById(R.id.radarChart);
        radarLegend = view.findViewById(R.id.radarLegend);
        sunburstChart = view.findViewById(R.id.sunburstChart);
        treemapChart = view.findViewById(R.id.treemapChart);
        flowChart = view.findViewById(R.id.flowChart);
        sunburstSelection = view.findViewById(R.id.sunburstSelection);
        treemapSelection = view.findViewById(R.id.treemapSelection);
        flowSelection = view.findViewById(R.id.flowSelection);
        heroDataStatus = view.findViewById(R.id.heroDataStatus);
        heroVideoCount = view.findViewById(R.id.heroVideoCount);
        heroViewCount = view.findViewById(R.id.heroViewCount);
        heroLinesCount = view.findViewById(R.id.heroLinesCount);
        applyHeroStatsLayout(view);
        insightSelection = view.findViewById(R.id.insightSelection);
        sectionWeibo = view.findViewById(R.id.sectionWeibo);
        weiboSummary = view.findViewById(R.id.weiboSummary);
        weiboList = view.findViewById(R.id.weiboList);
    }

    /**
     * 大字号辅助模式保持数值完整可读：三列横排在 200% 字体下会挤压单位，
     * 自动切成三行；普通字号仍沿用网页端的同排指标布局。
     */
    private void applyHeroStatsLayout(View root) {
        if (getResources().getConfiguration().fontScale < 1.5f) return;
        LinearLayout row = root.findViewById(R.id.heroStatsRow);
        if (row == null) return;
        row.setOrientation(LinearLayout.VERTICAL);
        int spacing = dimenPx(8);
        int dividerHeight = Math.max(1, dimenPx(1));
        LinearLayout[] stats = {
                root.findViewById(R.id.heroVideoStat),
                root.findViewById(R.id.heroViewStat),
                root.findViewById(R.id.heroLinesStat)
        };
        for (int i = 0; i < stats.length; i++) {
            LinearLayout stat = stats[i];
            if (stat == null) continue;
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) params.topMargin = spacing;
            stat.setLayoutParams(params);
        }
        int[] dividerIds = {R.id.heroStatsDividerOne, R.id.heroStatsDividerTwo};
        for (int id : dividerIds) {
            View divider = root.findViewById(id);
            if (divider == null) continue;
            row.removeView(divider);
        }
        for (int i = 0; i < stats.length; i++) {
            LinearLayout stat = stats[i];
            if (stat == null) continue;
            row.removeView(stat);
            if (i > 0 && i - 1 < dividerIds.length) {
                View divider = root.findViewById(dividerIds[i - 1]);
                if (divider != null) {
                    row.addView(divider);
                    LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, dividerHeight);
                    dividerParams.topMargin = spacing;
                    divider.setLayoutParams(dividerParams);
                }
            }
            row.addView(stat);
            LinearLayout.LayoutParams statParams = (LinearLayout.LayoutParams) stat.getLayoutParams();
            if (statParams == null) statParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dividerHeight);
            statParams.width = ViewGroup.LayoutParams.MATCH_PARENT;
            statParams.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            statParams.weight = 0f;
            statParams.topMargin = i > 0 ? spacing : 0;
            stat.setLayoutParams(statParams);
        }
    }

    /** 卡片标题是布局里的静态内容，但右侧指标会随筛选变化。 */
    private void bindCardHeaders(View root) {
        cardMetrics.clear();
        String[] titles = {
                "TOP 20 内容", "封面画廊", "表格联动", "年度投稿与累计增长",
                "发布时钟", "星期更新节奏",
                "月度投稿分布", "投稿间隔分层", "字幕规模累积", "荣誉里程碑",
                "时长 × 点赞率", "发布时段 × 星期热力", "最近一年投稿日历",
                "标签关键词云", "标签关联 · PMI", "互动构成", "年度播放趋势",
                "类型播放贡献", "播放量 × 点赞率", "账号 × 内容类型",
                "类型主题面积", "创作流向", "内容特征聚类", "相似内容检索",
                "类型 × 年代结构", "类型形态雷达"
        };
        String[] metricLabels = {
                "峰值", "封面", "记录", "年度数", "高峰", "最活跃", "峰值", "平均", "总量",
                "荣誉视频", "最佳区间", "高峰时段", "投稿日", "高频", "共现",
                "总量", "累计", "头部类型", "点赞率", "分支", "类型数",
                "流向", "群体", "候选", "组合", "类型"
        };
        String[] descriptions = {
                "按当前指标排序，点按条形可直接打开视频。",
                "按账号与年份筛选 16:9 封面墙，点按卡片进入视频详情。",
                "两张数据总表的记录规模、字段完整率、断更周期与同步时间。",
                "纵览每年投稿量与累计内容规模。",
                "一天中的发布落点，突出创作者的发布时间偏好。",
                "一周内的高频更新日与节奏起伏。",
                "全年十二个月的投稿热度分布。",
                "相邻投稿之间隔了多久，快速识别稳定更新期。",
                "字幕行与字符规模随时间累积的变化。",
                "获得站内收录与榜单认可的代表作品。",
                "不同视频时长对应的平均点赞率。",
                "发布小时与星期交叉后的活跃热区，横向滑动查看完整 24 小时。",
                "最近一年每天是否有投稿，空白同样有信息；滑动日历查看完整全年。",
                "高频标签与出现次数，点按可检索相关视频。",
                "标签共同出现强度，点按格子查看共现强度。",
                "点赞、投币、收藏等互动量的结构占比。",
                "每年播放量，观察内容影响力的时间分布。",
                "不同内容类型贡献的播放量排名。",
                "横轴为播放量，纵轴为点赞率，点按查看具体值。",
                "先看账号与类型的主分支，再点按星环扇区聚焦。",
                "按类型体量铺开主题面积，点按高亮查看。",
                "账号、内容类型与年代之间的投稿流向。",
                "依据播放、点赞、互动、字幕密度聚成内容群体。",
                "选择一条视频，寻找标签与主题最接近的内容。",
                "前八组「类型 × 五年代」组合的投稿规模。",
                "五个内容类型在字幕、播放与多样性上的形态差异。"
        };
        List<View> headingViews = collectViews(root, R.id.cardHeading);
        List<View> subheadingViews = collectViews(root, R.id.cardSubheading);
        List<View> metricViews = collectViews(root, R.id.cardMetric);
        for (int i = 0; i < headingViews.size() && i < titles.length; i++) {
            ((TextView) headingViews.get(i)).setText(titles[i]);
            if (i < metricViews.size()) {
                TextView metricView = (TextView) metricViews.get(i);
                metricView.setText(metricLabels[i]);
                cardMetrics.put(titles[i], metricView);
            }
            if (i < subheadingViews.size()) ((TextView) subheadingViews.get(i)).setText(descriptions[i]);
        }
        String[][] sections = {
                {"OVERVIEW / 00", "全站总览", "先看账号、类型、年度与弹幕的总体结构，再进入细分驾驶舱。"},
                {"RANKING / 01", "内容排名", "把全站内容按单项指标重新排序，再向下展开关键结论。"},
                {"DIGEST / 02", "关键结论", "把分散在节奏、结构与互动里的信号压缩成可读的结论。"},
                {"GALLERY / 03", "封面画廊", "按账号与年份翻看封面墙，保留网页端的视觉浏览入口。"},
                {"TIMELINE / 04", "创作节奏", "从时间到日历，看更新频率、峰值时段与长期积累。"},
                {"SEMANTICS / 05", "主题语义", "从标签共现与关联强度，理解内容真正围绕什么展开。"},
                {"ENGAGEMENT / 06", "互动热度", "播放、点赞、收藏与评论共同决定一条内容的影响力。"},
                {"STRUCTURE / 07", "深度结构", "把内容拆成账号、类型、年代与特征群体，观察分布和流向。"},
                {"ARCHIVE / 08", "微博归档", "站外动态与评论的本地快照，离线也能继续读。"}
        };
        View[] sectionViews = {sectionOverview, sectionRanking, sectionGallery, sectionRhythm,
                sectionTags, sectionHeat, sectionDeep, sectionWeibo};
        // 九段标题与八个导航分区并不一一对应：排名分区内部还包含独立的
        // “关键结论”标题。因此必须按屏幕自上而下的真实顺序赋值，不能把
        // 标题分别递归收集后按无关的子树顺序配对。
        List<View> sectionHeaders = new ArrayList<>();
        for (View sectionView : sectionViews) {
            if (sectionView == null) continue;
            collectViews(sectionView, R.id.sectionEyebrow, sectionHeaders);
        }
        for (int i = 0; i < sectionHeaders.size() && i < sections.length; i++) {
            View header = (View) sectionHeaders.get(i).getParent();
            ((TextView) header.findViewById(R.id.sectionEyebrow)).setText(sections[i][0]);
            ((TextView) header.findViewById(R.id.sectionHeading)).setText(sections[i][1]);
            ((TextView) header.findViewById(R.id.sectionSubheading)).setText(sections[i][2]);
        }
    }

    private List<View> collectViews(View view, int id) {
        List<View> views = new ArrayList<>();
        collectViews(view, id, views);
        return views;
    }

    private void collectViews(View view, int id, List<View> output) {
        if (view.getId() == id) output.add(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectViews(group.getChildAt(i), id, output);
            }
        }
    }

    private void setupSections() {
        MaterialButtonToggleGroup.OnButtonCheckedListener listener =
                (group, checkedId, isChecked) -> {
                    if (!isChecked || syncingSectionTabs) return;
                    if (checkedId == R.id.sectionOverviewButton) section = "overview";
                    else if (checkedId == R.id.sectionRankButton) section = "ranking";
                    else if (checkedId == R.id.sectionGalleryButton) section = "gallery";
                    else if (checkedId == R.id.sectionRhythmButton) section = "rhythm";
                    else if (checkedId == R.id.sectionTagButton) section = "tags";
                    else if (checkedId == R.id.sectionHeatButton) section = "heat";
                    else if (checkedId == R.id.sectionWeiboButton) section = "weibo";
                    else if (checkedId == R.id.sectionDeepButton) section = "deep";
                    syncSectionTabs(group, checkedId);
                    showSection();
                    ((androidx.core.widget.NestedScrollView) requireView().findViewById(
                            R.id.rankScrollView)).smoothScrollTo(0, 0);
                    // 页面首次绑定控件时还没有数据，稍后的 render() 会绘制默认分区。
                    if (renderedDataset != null) render();
                };
        sectionChipsTop.addOnButtonCheckedListener(listener);
        sectionChipsBottom.addOnButtonCheckedListener(listener);
        checkSectionButton(sectionButtonId(section));
        showSection();
    }

    private int sectionButtonId(String value) {
        if ("ranking".equals(value)) return R.id.sectionRankButton;
        if ("gallery".equals(value)) return R.id.sectionGalleryButton;
        if ("rhythm".equals(value)) return R.id.sectionRhythmButton;
        if ("tags".equals(value)) return R.id.sectionTagButton;
        if ("heat".equals(value)) return R.id.sectionHeatButton;
        if ("deep".equals(value)) return R.id.sectionDeepButton;
        if ("weibo".equals(value)) return R.id.sectionWeiboButton;
        return R.id.sectionOverviewButton;
    }

    private void checkSectionButton(int buttonId) {
        syncingSectionTabs = true;
        if (buttonId == R.id.sectionOverviewButton || buttonId == R.id.sectionRankButton
                || buttonId == R.id.sectionGalleryButton
                || buttonId == R.id.sectionRhythmButton) {
            sectionChipsBottom.clearChecked();
            sectionChipsTop.check(buttonId);
        } else {
            sectionChipsTop.clearChecked();
            sectionChipsBottom.check(buttonId);
        }
        syncingSectionTabs = false;
    }

    /** 两行分段导航共享一个选中状态，始终只允许一个分区处于选中态。 */
    private void syncSectionTabs(MaterialButtonToggleGroup source, int checkedId) {
        syncingSectionTabs = true;
        if (source == sectionChipsTop) sectionChipsBottom.clearChecked();
        else sectionChipsTop.clearChecked();
        syncingSectionTabs = false;
        if (source.getCheckedButtonId() != checkedId) {
            syncingSectionTabs = true;
            source.check(checkedId);
            syncingSectionTabs = false;
        }
    }

    private void showSection() {
        sectionOverview.setVisibility("overview".equals(section) ? View.VISIBLE : View.GONE);
        sectionRanking.setVisibility("ranking".equals(section) ? View.VISIBLE : View.GONE);
        sectionGallery.setVisibility("gallery".equals(section) ? View.VISIBLE : View.GONE);
        sectionRhythm.setVisibility("rhythm".equals(section) ? View.VISIBLE : View.GONE);
        sectionTags.setVisibility("tags".equals(section) ? View.VISIBLE : View.GONE);
        sectionHeat.setVisibility("heat".equals(section) ? View.VISIBLE : View.GONE);
        sectionWeibo.setVisibility("weibo".equals(section) ? View.VISIBLE : View.GONE);
        sectionDeep.setVisibility("deep".equals(section) ? View.VISIBLE : View.GONE);
    }

    private void setupMetricChips() {
        String[][] metrics = {{"view", "播放"}, {"sub_lines", "字幕行"},
                {"like", "点赞"}, {"danmaku", "弹幕"},
                {"coin", "投币"}, {"favorite", "收藏"}, {"reply", "评论"}, {"share", "分享"}};
        for (String[] item : metrics) {
            Chip chip = new Chip(requireContext());
            chip.setText(item[1]);
            chip.setCheckable(true);
            chip.setChecked(item[0].equals(metric));
            chip.setId(View.generateViewId());
            chip.setOnClickListener(v -> {
                metric = item[0];
                render();
            });
            metricChips.addView(chip);
        }
    }

    private void setupGeneratedViews() {
        if (pubWeekdayHeatmap != null) {
            pubWeekdayHeatmap.setHorizontalScrollMode(true);
            pubWeekdayHeatmap.setShowLegend(true);
            pubWeekdayHeatmap.setShowValues(true);
            pubWeekdayHeatmap.setOnCellSelectedListener((cell, row, column) ->
                    setCardMetric("发布时段 × 星期热力",
                            row + " " + column + " · " + Math.round(cell.value) + " 条"));
        }
        if (calendarHeatmap != null) {
            calendarHeatmap.setHorizontalScrollMode(true);
            calendarHeatmap.setShowLegend(true);
            calendarHeatmap.setOnCellSelectedListener((cell, row, column) ->
                    setCardMetric("最近一年投稿日历",
                            (column == null || column.trim().isEmpty() ? "所选日期" : column)
                                    + " · " + Math.round(cell.value) + " 条"));
        }
        if (tagMatrixHeatmap != null) {
            tagMatrixHeatmap.setHorizontalScrollMode(true);
            tagMatrixHeatmap.setShowLegend(true);
            tagMatrixHeatmap.setOnCellSelectedListener((cell, row, column) ->
                    setCardMetric("标签关联 · PMI",
                            row + " × " + column + " · " + String.format(
                                    java.util.Locale.CHINA, "%.2f", cell.value)));
        }
        if (tagCloud != null) {
            tagCloud.setOnTagClickListener(tag ->
                    ((MainActivity) requireActivity()).openVideos(null, tag));
        }
        if (sunburstChart != null) {
            sunburstChart.setOnNodeSelectedListener((label, count) ->
                    showStructureSelection(sunburstSelection, label + " · "
                            + count + " 个视频"));
        }
        if (treemapChart != null) {
            treemapChart.setOnItemSelectedListener((item, percent) ->
                    showStructureSelection(treemapSelection, item.label + " · "
                            + Math.round(item.value) + " 条 · "
                            + String.format(java.util.Locale.CHINA, "%.0f%%", percent)));
        }
        if (flowChart != null) {
            flowChart.setOnNodeSelectedListener((label, count) ->
                    showStructureSelection(flowSelection,
                            label + " · " + count + " 个视频"));
        }
    }

    private void showStructureSelection(TextView target, String value) {
        if (target == null || value == null || value.trim().isEmpty()) return;
        target.setText("已选：" + value);
        target.setVisibility(View.VISIBLE);
        revealSelection(target);
    }

    private void clearStructureSelections() {
        TextView[] selections = {sunburstSelection, treemapSelection, flowSelection};
        for (TextView selection : selections) {
            if (selection == null) continue;
            selection.setText("");
            selection.setVisibility(View.GONE);
        }
    }

    private void setupRankChart() {
        ChartStyler.horizontalBar(rankChart, requireContext());
        rankChart.setTouchEnabled(true);
        rankChart.setOnChartValueSelectedListener(new com.github.mikephil.charting.listener.OnChartValueSelectedListener() {
            @Override public void onValueSelected(Entry entry, com.github.mikephil.charting.highlight.Highlight highlight) {
                if (entry.getData() instanceof String) VideoDetailActivity.open(RankingsFragment.this, (String) entry.getData());
            }
            @Override public void onNothingSelected() {}
        });
        rankChart.getAxisLeft().setDrawGridLines(false);
        rankChart.getAxisLeft().setValueFormatter(numberFormatter());
        rankChart.setExtraBottomOffset(8f);
    }

    private void setupCharts() {
        ChartStyler.bar(clockChart, requireContext());
        ChartStyler.bar(weekdayChart, requireContext());
        ChartStyler.bar(monthChart, requireContext());
        ChartStyler.bar(durationChart, requireContext());
        ChartStyler.horizontalBar(gapChart, requireContext());
        setupAnnualChart();
        setupHonorChart();
        setupClusterChart();
        setupEngageChart();
        ChartStyler.scatter(engageScatterChart, requireContext());
        ChartStyler.horizontalBar(typeViewsChart, requireContext());
        ChartStyler.horizontalBar(structureChart, requireContext());
        ChartStyler.bar(yearViewsChart, requireContext());
        ChartStyler.line(cumulativeChart, requireContext());
        ChartStyler.radar(radarChart, requireContext());
    }

    private void setupAnnualChart() {
        ChartStyler.combined(annualChart, requireContext());
        annualChart.setDrawBarShadow(false);
        annualChart.setHighlightFullBarEnabled(false);
        annualChart.setDrawOrder(new CombinedChart.DrawOrder[]{
                CombinedChart.DrawOrder.BAR, CombinedChart.DrawOrder.LINE
        });
    }

    private void setupHonorChart() {
        ChartStyler.pie(honorChart, requireContext());
    }

    private void setupEngageChart() {
        ChartStyler.pie(engageChart, requireContext());
    }

    private void setupScatterChart(ScatterChart chart) {
        chart.getDescription().setEnabled(false);
        chart.setDrawGridBackground(false);
        chart.setPinchZoom(true);
        chart.setScaleEnabled(true);
        chart.getAxisRight().setEnabled(false);
        chart.getAxisLeft().setDrawGridLines(true);
        chart.getAxisLeft().setGridColor(ContextCompat.getColor(requireContext(), R.color.chart_grid));
        chart.getAxisLeft().setTextColor(axisColor());
        chart.getAxisLeft().setTextSize(10f);
        chart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        chart.getXAxis().setDrawGridLines(true);
        chart.getXAxis().setGridColor(ContextCompat.getColor(requireContext(), R.color.chart_grid));
        chart.getXAxis().setTextColor(axisColor());
        chart.getXAxis().setTextSize(10f);
        chart.getLegend().setEnabled(false);
    }

    private void setupClusterChart() {
        ChartStyler.scatter(clusterChart, requireContext());
        clusterChart.getLegend().setEnabled(true);
        clusterChart.getLegend().setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        clusterChart.getLegend().setOrientation(Legend.LegendOrientation.HORIZONTAL);
        clusterChart.getLegend().setTextColor(axisColor());
        clusterChart.getLegend().setTextSize(9f);
        clusterChart.getLegend().setWordWrapEnabled(true);
    }

    private com.github.mikephil.charting.formatter.ValueFormatter numberFormatter() {
        return new com.github.mikephil.charting.formatter.ValueFormatter() {
            @Override public String getFormattedValue(float value) {
                return UiUtils.axisNumber(requireContext(), value);
            }
        };
    }

    private int axisLabelCount(int maximum) {
        float width = getResources().getConfiguration().screenWidthDp;
        float fontScale = getResources().getConfiguration().fontScale;
        return Math.max(2, Math.min(maximum, (int) (width / (75f * Math.max(1f, fontScale)))));
    }

    private int axisColor() {
        return ContextCompat.getColor(requireContext(), R.color.text_secondary);
    }

    private void setupSimilarSpinner() {
        similarSource.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                DataModels.Dataset dataset = DataRepository.get().current();
                if (dataset == null || dataset.data == null || position < 0) return;
                dataset = selectedDataset(dataset);
                if (position >= dataset.data.videos.size()) return;
                DataModels.Video selected = sortByDate(dataset.data.videos).get(position);
                selectedSimilar = selected.bvid;
                renderSimilarItems(dataset, selected);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupGallery() {
        coverGalleryAdapter = new CoverGalleryAdapter(video ->
                VideoDetailActivity.open(this, video.bvid));
        coverGallery.setAdapter(coverGalleryAdapter);

        ArrayAdapter<String> accountAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item,
                java.util.Arrays.asList("全部账号", "主号", "小号"));
        accountAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        galleryAccount.setAdapter(accountAdapter);
        galleryAccount.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view,
                                                 int position, long id) {
                galleryShown = GALLERY_PAGE_SIZE;
                applyGalleryFilter();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        galleryYear.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view,
                                                 int position, long id) {
                galleryShown = GALLERY_PAGE_SIZE;
                applyGalleryFilter();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        galleryMore.setOnClickListener(v -> {
            galleryShown += GALLERY_PAGE_SIZE;
            renderGalleryItems();
        });
    }

    @Override
    public void onDataChanged() {
        if (getView() == null) return;
        if (isResumed() && !isHidden()) render();
        else renderPending = true;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (renderPending) {
            renderPending = false;
            render();
        }
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && isResumed() && renderPending) {
            renderPending = false;
            render();
        }
    }

    @Override
    public void onDestroyView() {
        DataRepository.get().removeListener(this);
        rankAdapter = null;
        renderPending = false;
        super.onDestroyView();
    }

    private void render() {
        DataModels.Dataset dataset = DataRepository.get().current();
        if (getView() == null) return;
        if (dataset == null || dataset.site != MainActivity.currentSite() || dataset.data == null) {
            insightSelection.setText("正在读取分析数据…");
            renderedDataset = null;
            heroVideoCount.setText("—");
            heroViewCount.setText("—");
            heroLinesCount.setText("—");
            heroDataStatus.setText(MainActivity.currentSite().title.replace("百科", "")
                    + " · 正在读取本地归档");
            return;
        }
        dataset = selectedDataset(dataset);
        renderedDataset = dataset;
        updateHero(dataset);
        String selection = ((MainActivity) requireActivity()).filter().summary();
        insightSelection.setText(selection == null || selection.trim().isEmpty()
                ? "筛选范围  全部内容" : "筛选  " + selection);
        insightSelection.setOnClickListener(v -> ((MainActivity) requireActivity()).showFilters());
        renderActiveSection(dataset);
    }

    /**
     * 只构建当前可见分区。旧实现会在打开榜单时同步创建另外五个隐藏分区的
     * 二十多个图表与微博卡片，在手机模拟器上会造成数十秒白屏。
     */
    private void renderActiveSection(DataModels.Dataset dataset) {
        switch (section) {
            case "overview":
                renderOverview(dataset);
                break;
            case "gallery":
                renderGallery(dataset);
                break;
            case "rhythm":
                renderTableSync(dataset);
                renderSourceStructure(dataset);
                renderAnnual(dataset);
                renderClock(dataset);
                renderWeekday(dataset);
                renderMonth(dataset);
                renderGapBands(dataset);
                renderCumulative(dataset);
                renderPubWeekdayHeatmap(dataset);
                renderCalendarHeatmap(dataset);
                renderHonors(dataset);
                renderDuration(dataset);
                break;
            case "tags":
                renderTags(dataset);
                break;
            case "heat":
                renderHeat(dataset);
                break;
            case "weibo":
                renderWeibo(dataset);
                break;
            case "deep":
                renderClusters(dataset);
                renderStructure(dataset);
                renderRadar(dataset);
                renderSimilar(dataset);
                renderDeepStructure(dataset);
                renderDeepDetails(dataset);
                renderCommentInsights(dataset);
                break;
            default:
                renderRanking(dataset);
                renderInsights(dataset);
                break;
        }
    }

    private void updateHero(DataModels.Dataset dataset) {
        int count = dataset.data.videos.size();
        double views = 0;
        long lines = 0;
        for (DataModels.Video video : dataset.data.videos) {
            views += video.view;
            lines += video.sub_lines;
        }
        heroVideoCount.setText(String.valueOf(count));
        heroViewCount.setText(UiUtils.number(requireContext(), views));
        heroLinesCount.setText(UiUtils.number(requireContext(), lines));
        DataRepository repository = DataRepository.get();
        boolean loading = repository.isLoading(dataset.site);
        String status = dataset.fromCache ? "本地归档" : "已同步";
        if (loading) status += " · 更新中";
        String error = repository.error(dataset.site);
        if (error != null && !error.isEmpty()) status = "离线可用";
        heroDataStatus.setText(dataset.site.title.replace("百科", "") + " · " + status);
    }

    private DataModels.Dataset selectedDataset(DataModels.Dataset source) {
        DataModels.RawData data = new DataModels.RawData();
        // 筛选只改变视频集合；档案、表格同步信息和全站弹幕年度快照仍来自当前站点。
        data.docx_version = source.data.docx_version;
        data.table_sync = source.data.table_sync;
        data.yearly_danmaku = source.data.yearly_danmaku;
        data.insights_generated_at = source.data.insights_generated_at;
        data.followers = source.data.followers;
        data.profiles = source.data.profiles;
        data.weibo = source.data.weibo;
        data.videos = ((MainActivity) requireActivity()).selectedVideos(source.data);
        Map<String, Double> counts = new HashMap<>();
        for (DataModels.Video video : data.videos) for (DataModels.Meme meme : video.memes)
            counts.merge(meme.content, meme.count, Double::sum);
        for (Map.Entry<String, Double> entry : counts.entrySet()) {
            DataModels.Meme meme = new DataModels.Meme(); meme.content = entry.getKey(); meme.count = entry.getValue();
            data.top_memes.add(meme);
        }
        data.top_memes.sort((a, b) -> Double.compare(b.count, a.count));
        return new DataModels.Dataset(source.site, data, source.quiz, source.fromCache);
    }

    private void renderRanking(DataModels.Dataset dataset) {
        List<DataModels.Video> sorted = new ArrayList<>(dataset.data.videos);
        sorted.sort((a, b) -> Double.compare(b.metric(metric), a.metric(metric)));
        List<DataModels.Video> top = sorted.subList(0, Math.min(20, sorted.size()));
        setCardMetric("TOP 20 内容", top.isEmpty() ? "暂无"
                : UiUtils.number(requireContext(), top.get(0).metric(metric)));
        // 复用同一个适配器实例，保留 ViewHolder 复用池与滚动位置（旧实现每次新建适配器）。
        if (rankAdapter == null) {
            rankAdapter = new RankingAdapter(requireContext(), new ArrayList<>(), metric,
                    video -> VideoDetailActivity.open(this, video.bvid));
            rankList.setAdapter(rankAdapter);
        }
        rankAdapter.submit(new ArrayList<>(top), metric);

        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (int i = top.size() - 1; i >= 0; i--) {
            DataModels.Video video = top.get(i);
            entries.add(new BarEntry(labels.size(), (float) video.metric(metric), video.bvid));
            labels.add("#" + (i + 1) + "  " + UiUtils.number(requireContext(), video.metric(metric)));
        }
        BarDataSet set = new BarDataSet(entries, "榜值");
        ChartStyler.horizontalGradient(set, requireContext(), 1);
        set.setDrawValues(false);
        int chartHeight = dimenPx(top.size() > 12 ? 440 : 320);
        ViewGroup.LayoutParams chartParams = rankChart.getLayoutParams();
        if (chartParams.height != chartHeight) {
            chartParams.height = chartHeight;
            rankChart.setLayoutParams(chartParams);
        }
        rankChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        rankChart.getXAxis().setTextSize(top.size() > 12 ? 8.5f : 9f);
        rankChart.getXAxis().setLabelCount(Math.max(2, labels.size()), false);
        if (entries.isEmpty()) { rankChart.clear(); rankChart.setNoDataText("暂无符合条件的视频"); return; }
        rankChart.setData(new BarData(set));
        rankChart.invalidate();
    }

    private void renderInsights(DataModels.Dataset dataset) {
        DataModels.RawData data = dataset.data;
        insightContainer.removeAllViews();
        Map<String, Integer> types = new LinkedHashMap<>();
        Map<String, Integer> accounts = new LinkedHashMap<>();
        Map<String, Integer> tags = new LinkedHashMap<>();
        Map<Integer, Integer> weekdays = new HashMap<>();
        double interaction = 0;
        TreeMap<String, List<LocalDate>> dates = new TreeMap<>();
        for (DataModels.Video video : data.videos) {
            String type = video.type == null || video.type.isEmpty() ? "未标注" : video.type;
            types.put(type, types.getOrDefault(type, 0) + 1);
            accounts.put(video.account, accounts.getOrDefault(video.account, 0) + 1);
            for (DataModels.Tag tag : video.tags) tags.put(tag.name, tags.getOrDefault(tag.name, 0) + 1);
            LocalDate date = parseDate(video);
            if (date != null) {
                weekdays.merge(date.getDayOfWeek().getValue(), 1, Integer::sum);
                dates.computeIfAbsent(video.account, key -> new ArrayList<>()).add(date);
            }
            interaction += video.interactionRate();
        }
        int count = data.videos.size();
        long gap = 0; int intervals = 0;
        for (List<LocalDate> accountDates : dates.values()) {
            java.util.Collections.sort(accountDates);
            for (int i = 1; i < accountDates.size(); i++) {
                gap += java.time.temporal.ChronoUnit.DAYS.between(accountDates.get(i - 1), accountDates.get(i)); intervals++;
            }
        }
        String[][] facts = {
                {"平均互动率", count == 0 ? "暂无数据"
                        : String.format(java.util.Locale.CHINA, "%.2f%%", interaction / count)},
                {"可阅读字幕覆盖", (int) data.videos.stream()
                        .filter(v -> v.subtitle_available_lines > 0).count() + " / " + count},
                {"平均更新间隔", intervals == 0 ? "暂无足够投稿"
                        : String.format(java.util.Locale.CHINA, "%.1f 天", gap / (double) intervals)},
                {"最常见类型", maxEntry(types)},
                {"账号分布", mapToText(accounts)},
                {"高频标签", maxEntry(tags)},
                {"最活跃星期", weekdayName(maxNumericKey(weekdays))},
                {"最强弹幕梗", data.top_memes.isEmpty() ? "暂无"
                        : data.top_memes.get(0).content + " · " + (int) data.top_memes.get(0).count + " 次"}
        };
        for (int i = 0; i < facts.length; i += 2) {
            addKpiRow(insightContainer, facts[i], i + 1 < facts.length ? facts[i + 1] : null);
        }
        setCardMetric("账号 × 内容类型", accounts.size() + " 账号 · " + types.size() + " 类型");
        setCardMetric("类型主题面积", types.size() + " 类型");
        setCardMetric("内容特征聚类", "4 个群体");
    }

    /**
     * 总览补齐网页端最先呈现的一级视角：账号、类型、年度、弹幕、名梗与 UP 主档案。
     * 动态卡片只在进入总览时构建，避免影响其他分区的首帧速度。
     */
    private void renderOverview(DataModels.Dataset dataset) {
        overviewCards.removeAllViews();
        DataModels.RawData data = dataset.data;
        List<DataModels.Video> videos = data.videos;
        Map<String, Integer> accountCounts = new LinkedHashMap<>();
        Map<String, Integer> typeCounts = new LinkedHashMap<>();
        for (DataModels.Video video : videos) {
            accountCounts.merge(shortAccount(video.account), 1, Integer::sum);
            typeCounts.merge(cleanLabel(video.type, "未标注"), 1, Integer::sum);
        }
        List<Map.Entry<String, Integer>> accounts = rank(accountCounts);
        List<Map.Entry<String, Integer>> types = rank(typeCounts);

        // 总览摘要卡
        View summary = LayoutInflater.from(requireContext())
                .inflate(R.layout.view_generated_chart_card, overviewCards, false);
        ((TextView) summary.findViewById(R.id.generatedChartTitle)).setText("数据摘要");
        ((TextView) summary.findViewById(R.id.generatedChartMetric)).setText(
                videos.size() + " 条内容");
        ((TextView) summary.findViewById(R.id.generatedChartSubtitle)).setText(
                "所选筛选范围内，按账号、类型、年度、弹幕与字幕规模建立全站一级视角。");
        LinearLayout summaryHost = summary.findViewById(R.id.generatedChartContent);
        addOverviewMetricGrid(summaryHost, videos, accounts, types);
        overviewCards.addView(summary);

        // 账号分布
        com.github.mikephil.charting.charts.HorizontalBarChart account =
                new com.github.mikephil.charting.charts.HorizontalBarChart(requireContext());
        accountChart = account;
        ChartStyler.horizontalBar(account, requireContext());
        addGeneratedCard("账号分布", metricsText(accounts.isEmpty(), "账号"),
                "主号与小号的投稿占比，横向条便于在窄屏读取完整名称。", account,
                dimenPx(insetHeight(160)));
        renderBar(account, accounts, true, 2, false);

        // 类型排行
        com.github.mikephil.charting.charts.HorizontalBarChart type =
                new com.github.mikephil.charting.charts.HorizontalBarChart(requireContext());
        typeChart = type;
        ChartStyler.horizontalBar(type, requireContext());
        addGeneratedCard("内容类型排行", types.isEmpty() ? "暂无类型"
                        : types.get(0).getKey() + " · " + types.get(0).getValue(),
                "按筛选结果计数，最多展示 10 个主要类型。", type,
                dimenPx(insetHeight(220)));
        renderBar(type, types.subList(0, Math.min(10, types.size())), true, 6, true);

        // 年度投稿 / 账号类型结构
        TreeMap<Integer, Integer> annual = new TreeMap<>();
        for (DataModels.Video video : videos) {
            LocalDate date = parseDate(video);
            if (date != null) annual.merge(date.getYear(), 1, Integer::sum);
        }
        BarChart yearChart = new BarChart(requireContext());
        yearChart.setId(View.generateViewId());
        ChartStyler.bar(yearChart, requireContext());
        addGeneratedCard("年度投稿规模", annual.isEmpty() ? "暂无年度数据"
                : annual.lastKey() + " · " + annual.lastEntry().getValue(),
                "按年份累计视频数量，作为后续节奏与增长分析的入口。", yearChart,
                dimenPx(insetHeight(180)));
        renderYearBars(yearChart, annual);

        // 网页端总览的「年度投稿与累计增长」旁边还有独立的字幕规模累积曲线。
        // 手机端拆成两张卡，避免双 Y 轴与柱线组合在 360dp 宽度内挤成一团。
        com.github.mikephil.charting.charts.LineChart overviewCumulative =
                new com.github.mikephil.charting.charts.LineChart(requireContext());
        ChartStyler.line(overviewCumulative, requireContext());
        double totalSubtitleLines = renderCumulativeChart(overviewCumulative, videos);
        addGeneratedCard("字幕规模累积曲线",
                totalSubtitleLines <= 0 ? "暂无字幕数据"
                        : UiUtils.number(requireContext(), totalSubtitleLines) + " 行",
                "按发布时间依次累计可阅读字幕行与字符数；左右拖动图表可查看局部变化。",
                overviewCumulative, dimenPx(190));

        // 年度 × 类型堆叠
        ChromogramView stack = new ChromogramView(requireContext());
        typeStackChart = stack;
        addGeneratedCard("年度 × 类型结构", types.isEmpty() ? "暂无结构"
                : types.get(0).getKey() + " 为主",
                "点按年份柱查看当年各类型投稿组成；颜色图例可横向阅读。", stack,
                dimenPx(insetHeight(230)));
        renderTypeStack(stack, videos, types);

        // 弹幕年度活跃
        BarChart danmaku = new BarChart(requireContext());
        danmakuChart = danmaku;
        ChartStyler.bar(danmaku, requireContext());
        addGeneratedCard("弹幕年度活跃", data.yearly_danmaku.isEmpty() ? "暂无弹幕"
                : data.yearly_danmaku.size() + " 个年度",
                "弹幕历史归档的年度活跃度，数据为空时保留明确空态。", danmaku,
                dimenPx(insetHeight(180)));
        renderDanmakuChart(danmaku, data);

        // 名梗榜：横向 Top 10，点按直接检索
        com.github.mikephil.charting.charts.HorizontalBarChart memes =
                new com.github.mikephil.charting.charts.HorizontalBarChart(requireContext());
        ChartStyler.horizontalBar(memes, requireContext());
        List<Map.Entry<String, Integer>> memeList = memeTop(data.top_memes, 10);
        addGeneratedCard("全站名梗榜", memeList.isEmpty() ? "暂无名梗"
                        : memeList.get(0).getKey(),
                "重复弹幕最多的 Top 10；点按条目查看或检索相关视频。", memes,
                dimenPx(insetHeight(220)));
        renderMemeChart(memes, memeList);

        // UP 主档案（网页端已有的文本卡）
        if (!data.profiles.isEmpty()) {
            View profileCard = LayoutInflater.from(requireContext())
                    .inflate(R.layout.view_generated_chart_card, overviewCards, false);
            ((TextView) profileCard.findViewById(R.id.generatedChartTitle)).setText("UP 主档案");
            ((TextView) profileCard.findViewById(R.id.generatedChartMetric)).setText(
                    data.profiles.size() + " 位");
            ((TextView) profileCard.findViewById(R.id.generatedChartSubtitle)).setText(
                    "账号简介与粉丝规模，作为内容更新的背景身份信息。");
            LinearLayout profileHost = profileCard.findViewById(R.id.generatedChartContent);
            for (DataModels.Profile profile : data.profiles.values()) {
                addGeneratedInfoRow(profileHost, profile.name,
                        "粉丝 " + UiUtils.number(requireContext(), profile.fans)
                                + (profile.sign == null || profile.sign.isEmpty()
                                ? "" : " · " + profile.sign), false);
            }
            overviewCards.addView(profileCard);
        }
    }

    /**
     * 封面画廊沿用网页端的内容顺序，但只构建当前可见批次。
     * 普通手机两列、宽屏三列，避免把桌面 220dp 最小列宽直接套到 360dp 屏幕。
     */
    private void renderGallery(DataModels.Dataset dataset) {
        List<DataModels.Video> all = sortByDate(dataset.data.videos);
        gallerySource = all;
        TreeMap<String, String> years = new TreeMap<>(java.util.Collections.reverseOrder());
        for (DataModels.Video video : all) {
            if (video.date != null && video.date.length() >= 4) {
                years.put(video.date.substring(0, 4), video.date.substring(0, 4));
            }
        }

        String selectedYear = galleryYear.getSelectedItem() == null ? "all"
                : galleryYear.getSelectedItem().toString();
        List<String> yearOptions = new ArrayList<>();
        yearOptions.add("全部年份");
        yearOptions.addAll(years.values());
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, yearOptions);
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        galleryYear.setAdapter(yearAdapter);
        int yearIndex = yearOptions.indexOf(selectedYear);
        galleryYear.setSelection(yearIndex < 0 ? 0 : yearIndex, false);

        applyGalleryFilter();
    }

    private void applyGalleryFilter() {
        galleryFiltered.clear();
        if (gallerySource == null || gallerySource.isEmpty()) {
            renderGalleryItems();
            return;
        }
        String account = galleryAccount.getSelectedItem() == null ? "全部账号"
                : galleryAccount.getSelectedItem().toString();
        String year = galleryYear.getSelectedItem() == null ? "全部年份"
                : galleryYear.getSelectedItem().toString();
        for (DataModels.Video video : gallerySource) {
            if (video.pic == null || video.pic.trim().isEmpty()) continue;
            String accountLabel = accountLabel(video.account);
            if ("主号".equals(account) && !"主号".equals(accountLabel)) continue;
            if ("小号".equals(account) && !"小号".equals(accountLabel)) continue;
            if (!"全部年份".equals(year) && (video.date == null
                    || !video.date.startsWith(year))) continue;
            galleryFiltered.add(video);
        }
        galleryShown = Math.max(GALLERY_PAGE_SIZE, Math.min(galleryShown,
                Math.max(galleryFiltered.size(), GALLERY_PAGE_SIZE)));
        renderGalleryItems();
    }

    private void renderGalleryItems() {
        if (coverGalleryAdapter == null || galleryCount == null) return;
        int shown = Math.min(galleryFiltered.size(), galleryShown);
        List<DataModels.Video> visible = new ArrayList<>(
                galleryFiltered.subList(0, Math.max(0, shown)));
        coverGalleryAdapter.submit(visible);
        galleryCount.setText(galleryFiltered.size() + " 个封面 · 已显示 " + shown
                + (galleryFiltered.isEmpty() ? " · 当前筛选暂无封面" : ""));
        galleryMore.setVisibility(shown < galleryFiltered.size()
                ? View.VISIBLE : View.GONE);
        setCardMetric("封面画廊", galleryFiltered.isEmpty() ? "暂无封面"
                : galleryFiltered.size() + " 封面");
    }

    private String accountLabel(String account) {
        if (account == null || account.isEmpty()) return "未知账号";
        return account.contains("小号") ? "小号" : "主号";
    }

    private void addOverviewMetricGrid(LinearLayout host, List<DataModels.Video> videos,
                                       List<Map.Entry<String, Integer>> accounts,
                                       List<Map.Entry<String, Integer>> types) {
        double views = 0;
        long lines = 0;
        double likes = 0;
        for (DataModels.Video video : videos) {
            views += video.view;
            lines += video.sub_lines;
            likes += video.like;
        }
        String[][] metrics = {
                {"内容", String.valueOf(videos.size())},
                {"播放", UiUtils.number(requireContext(), views)},
                {"字幕行", UiUtils.number(requireContext(), lines)},
                {"点赞", UiUtils.number(requireContext(), likes)},
                {"主分支", accounts.isEmpty() ? "—" : accounts.get(0).getKey()},
                {"类型", types.isEmpty() ? "—" : types.get(0).getKey()}
        };
        LinearLayout grid = new LinearLayout(requireContext());
        grid.setOrientation(LinearLayout.VERTICAL);
        host.addView(grid, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        for (int i = 0; i < metrics.length; i += 2) {
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) rowParams.topMargin = dimenPx(7);
            row.setLayoutParams(rowParams);
            addMiniMetric(row, metrics[i][0], metrics[i][1]);
            if (i + 1 < metrics.length) {
                View gap = new View(requireContext());
                row.addView(gap, new LinearLayout.LayoutParams(dimenPx(8), 1));
                addMiniMetric(row, metrics[i + 1][0], metrics[i + 1][1]);
            }
            grid.addView(row);
        }
    }

    private void addMiniMetric(LinearLayout row, String label, String value) {
        LinearLayout box = new LinearLayout(requireContext());
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dimenPx(10), dimenPx(8), dimenPx(10), dimenPx(8));
        box.setBackgroundResource(R.drawable.bg_insight_metric);
        LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(box, boxParams);
        TextView title = new TextView(requireContext());
        title.setText(label);
        title.setTextSize(10);
        title.setTextColor(axisColor());
        box.addView(title);
        TextView number = new TextView(requireContext());
        number.setText(value);
        number.setTextSize(14);
        number.setTypeface(number.getTypeface(), android.graphics.Typeface.BOLD);
        number.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        number.setMaxLines(1);
        number.setEllipsize(android.text.TextUtils.TruncateAt.END);
        box.addView(number);
    }

    private void addGeneratedCard(String title, String metric, String subtitle,
                                  View chart, int chartHeight) {
        addGeneratedCard(overviewCards, title, metric, subtitle, chart, chartHeight);
    }

    private void addGeneratedCard(LinearLayout container, String title, String metric,
                                  String subtitle, View chart, int chartHeight) {
        View card = LayoutInflater.from(requireContext())
                .inflate(R.layout.view_generated_chart_card, container, false);
        ((TextView) card.findViewById(R.id.generatedChartTitle)).setText(title);
        TextView metricView = card.findViewById(R.id.generatedChartMetric);
        metricView.setText(metric);
        metricView.setVisibility(metric == null || metric.trim().isEmpty()
                ? View.GONE : View.VISIBLE);
        ((TextView) card.findViewById(R.id.generatedChartSubtitle)).setText(subtitle);
        LinearLayout host = card.findViewById(R.id.generatedChartContent);
        host.addView(chart, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, chartHeight));
        container.addView(card);
    }

    private void addGeneratedInfoRow(LinearLayout host, String title, String body,
                                     boolean clickable) {
        View row = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_insight, host, false);
        ((TextView) row.findViewById(R.id.title)).setText(title);
        ((TextView) row.findViewById(R.id.body)).setText(body);
        row.setClickable(clickable);
        host.addView(row);
    }

    private void renderBar(com.github.mikephil.charting.charts.HorizontalBarChart chart,
                           List<Map.Entry<String, Integer>> entries,
                           boolean reverse, int colorIndex, boolean values) {
        if (entries.isEmpty()) {
            chart.clear();
            chart.setNoDataText("当前筛选无数据");
            return;
        }
        List<BarEntry> bars = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int size = entries.size();
        for (int i = 0; i < size; i++) {
            Map.Entry<String, Integer> entry = reverse ? entries.get(size - 1 - i) : entries.get(i);
            bars.add(new BarEntry(labels.size(), entry.getValue()));
            labels.add(entry.getKey() + "  " + entry.getValue());
        }
        BarDataSet set = new BarDataSet(bars, "数量");
        ChartStyler.horizontalGradient(set, requireContext(), colorIndex);
        if (values) ChartStyler.showBarValues(set, requireContext());
        else set.setDrawValues(false);
        chart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        chart.getXAxis().setLabelCount(Math.max(2, labels.size()), false);
        chart.getXAxis().setTextSize(size > 6 ? 9f : 10f);
        chart.setData(new BarData(set));
        chart.invalidate();
    }

    private void renderYearBars(BarChart chart, TreeMap<Integer, Integer> annual) {
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int index = 0;
        for (Map.Entry<Integer, Integer> entry : annual.entrySet()) {
            entries.add(new BarEntry(index++, entry.getValue()));
            labels.add(String.valueOf(entry.getKey()));
        }
        if (entries.isEmpty()) {
            chart.clear();
            chart.setNoDataText("当前筛选无数据");
            return;
        }
        BarDataSet set = new BarDataSet(entries, "年度投稿");
        ChartStyler.verticalGradient(set, requireContext(), 2);
        chart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        chart.getXAxis().setLabelCount(axisLabelCount(Math.min(6, labels.size())), false);
        chart.setData(new BarData(set));
        chart.invalidate();
    }

    private void renderDanmakuChart(BarChart chart, DataModels.RawData data) {
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int index = 0;
        for (Map.Entry<String, Long> entry : data.yearly_danmaku.entrySet()) {
            entries.add(new BarEntry(index++, entry.getValue()));
            labels.add(entry.getKey());
        }
        if (entries.isEmpty()) {
            chart.clear();
            chart.setNoDataText("暂未收录年度弹幕");
            return;
        }
        BarDataSet set = new BarDataSet(entries, "弹幕数");
        ChartStyler.verticalGradient(set, requireContext(), 0);
        chart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        chart.getXAxis().setLabelCount(axisLabelCount(Math.min(6, labels.size())), false);
        chart.setData(new BarData(set));
        chart.invalidate();
    }

    private void renderMemeChart(
            com.github.mikephil.charting.charts.HorizontalBarChart chart,
            List<Map.Entry<String, Integer>> memes) {
        if (memes.isEmpty()) {
            chart.clear();
            chart.setNoDataText("当前筛选无弹幕梗");
            return;
        }
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (int i = memes.size() - 1; i >= 0; i--) {
            Map.Entry<String, Integer> entry = memes.get(i);
            entries.add(new BarEntry(labels.size(), entry.getValue(), entry.getKey()));
            labels.add(shortText(entry.getKey(), 8) + "  " + entry.getValue());
        }
        BarDataSet set = new BarDataSet(entries, "弹幕梗");
        ChartStyler.horizontalGradient(set, requireContext(), 3);
        chart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        chart.getXAxis().setLabelCount(Math.max(2, labels.size()), false);
        chart.getXAxis().setTextSize(9f);
        chart.setData(new BarData(set));
        chart.setOnChartValueSelectedListener(new com.github.mikephil.charting.listener.OnChartValueSelectedListener() {
            @Override public void onValueSelected(Entry entry,
                                                  com.github.mikephil.charting.highlight.Highlight highlight) {
                if (entry.getData() instanceof String) {
                    ((MainActivity) requireActivity()).openVideos(null, (String) entry.getData());
                }
            }
            @Override public void onNothingSelected() {}
        });
        chart.invalidate();
    }

    private List<Map.Entry<String, Integer>> memeTop(List<DataModels.Meme> memes, int limit) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        if (memes != null) {
            for (DataModels.Meme meme : memes) {
                if (meme.content != null && !meme.content.isEmpty()) {
                    counts.merge(meme.content, (int) Math.round(meme.count), Integer::sum);
                }
            }
        }
        List<Map.Entry<String, Integer>> ranked = rank(counts);
        return ranked.subList(0, Math.min(limit, ranked.size()));
    }

    private void renderTypeStack(ChromogramView view, List<DataModels.Video> videos,
                                 List<Map.Entry<String, Integer>> types) {
        if (videos.isEmpty()) {
            view.setData(new ArrayList<>(), new ArrayList<>(), new int[0]);
            return;
        }
        int typeLimit = Math.min(7, types.size());
        List<String> categories = new ArrayList<>();
        Map<String, Integer> categoryIndex = new LinkedHashMap<>();
        for (int i = 0; i < typeLimit; i++) {
            categories.add(types.get(i).getKey());
            categoryIndex.put(types.get(i).getKey(), i);
        }
        int otherIndex = categories.size();
        categories.add("其他");
        TreeMap<Integer, ChromogramView.Column> byYear = new TreeMap<>();
        for (DataModels.Video video : videos) {
            LocalDate date = parseDate(video);
            if (date == null) continue;
            ChromogramView.Column column = byYear.computeIfAbsent(date.getYear(),
                    year -> new ChromogramView.Column(String.valueOf(year)));
            String type = cleanLabel(video.type, "未标注");
            int category = categoryIndex.getOrDefault(type, otherIndex);
            boolean found = false;
            for (ChromogramView.Segment segment : column.segments) {
                if (segment.category == category) {
                    // Segment 的值保持只读，改用一个可写的内部列表重建。
                    found = true;
                    break;
                }
            }
            if (!found) column.segments.add(new ChromogramView.Segment(category, 0));
        }
        // 第二遍累加，按“年份 → 类型”写入各柱段高度。
        for (DataModels.Video video : videos) {
            LocalDate date = parseDate(video);
            if (date == null) continue;
            ChromogramView.Column column = byYear.get(date.getYear());
            if (column == null) continue;
            String type = cleanLabel(video.type, "未标注");
            int category = categoryIndex.getOrDefault(type, otherIndex);
            for (int i = 0; i < column.segments.size(); i++) {
                if (column.segments.get(i).category == category) {
                    column.segments.get(i).value += 1f;
                    break;
                }
            }
        }
        int[] colors = new int[categories.size()];
        for (int i = 0; i < colors.length; i++) colors[i] = ChartPalette.color(requireContext(), i);
        view.setData(new ArrayList<>(byYear.values()), categories, colors);
        view.setOnColumnSelectedListener((column, detail) ->
                setGeneratedMetric(view, column + " 年 · " + detail));
    }

    private void setGeneratedMetric(View view, String value) {
        // 点按结果单独占一行，长标签在辅助功能字号下可以完整换行。
        View parent = view;
        while (parent != null) {
            if (parent.getId() == R.id.generatedChartHost) {
                View card = (View) parent.getParent();
                if (card != null) {
                    TextView selection = card.findViewById(R.id.generatedChartSelection);
                    if (selection != null && value != null && !value.trim().isEmpty()) {
                        selection.setText("已选：" + value);
                        selection.setVisibility(View.VISIBLE);
                        revealSelection(selection);
                    }
                }
                return;
            }
            parent = parent.getParent() instanceof View ? (View) parent.getParent() : null;
        }
    }

    /** 点按图表后把结果条滚到可见区域，避免摘要只更新在屏幕之外。 */
    private void revealSelection(TextView selection) {
        selection.post(() -> selection.requestRectangleOnScreen(
                new android.graphics.Rect(0, 0,
                        Math.max(1, selection.getWidth()),
                        Math.max(1, selection.getHeight())),
                true));
    }

    private String shortAccount(String account) {
        if (account == null || account.isEmpty()) return "未知账号";
        return account.contains("小号") ? "小号" : "主号";
    }

    private String shortText(String value, int limit) {
        if (value == null) return "";
        return value.length() <= limit ? value : value.substring(0, limit) + "…";
    }

    private String metricsText(boolean empty, String label) {
        return empty ? "暂无" + label : label;
    }

    private int dimenPx(float value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics());
    }

    private float insetHeight(float dpValue) {
        return dpValue;
    }

    /** 两条一组的结论卡，比整列大卡更适合手机端的短信息。 */
    private void addKpiRow(LinearLayout container, String[] left, String[] right) {
        if (container == null) return;
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        int gap = (int) (8 * getResources().getDisplayMetrics().density);
        if (container.getChildCount() > 0) rowParams.topMargin = gap;
        row.setLayoutParams(rowParams);
        addKpiCard(row, left);
        if (right != null) {
            View spacer = new View(requireContext());
            row.addView(spacer, new LinearLayout.LayoutParams(gap, 1));
            addKpiCard(row, right);
        }
        container.addView(row);
    }

    private void addKpiCard(LinearLayout row, String[] data) {
        View card = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_insight_kpi, row, false);
        ((TextView) card.findViewById(R.id.title)).setText(data[0]);
        ((TextView) card.findViewById(R.id.body)).setText(data[1]);
        if (row.getChildCount() == 0) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            card.setLayoutParams(params);
        } else {
            card.setLayoutParams(new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
        row.addView(card);
    }

    private void setCardMetric(String title, String value) {
        TextView metric = cardMetrics.get(title);
        if (metric != null && value != null && !value.trim().isEmpty()) metric.setText(value);
    }

    private void renderAnnual(DataModels.Dataset dataset) {
        TreeMap<Integer, Integer> yearly = new TreeMap<>();
        for (DataModels.Video video : dataset.data.videos) {
            LocalDate date = parseDate(video);
            if (date != null) yearly.merge(date.getYear(), 1, Integer::sum);
        }
        List<BarEntry> bars = new ArrayList<>();
        List<Entry> line = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int cumulative = 0;
        int index = 0;
        Map.Entry<Integer, Integer> peak = null;
        for (Map.Entry<Integer, Integer> entry : yearly.entrySet()) {
            cumulative += entry.getValue();
            bars.add(new BarEntry(index, entry.getValue()));
            line.add(new Entry(index, cumulative));
            labels.add(String.valueOf(entry.getKey()));
            if (peak == null || entry.getValue() > peak.getValue()) peak = entry;
            index++;
        }
        setCardMetric("年度投稿与累计增长", peak == null ? "暂无"
                : peak.getKey() + " · " + peak.getValue());
        if (bars.isEmpty()) { annualChart.clear(); annualChart.setNoDataText("暂无投稿数据"); return; }
        BarDataSet barSet = new BarDataSet(bars, "年度投稿");
        ChartStyler.verticalGradient(barSet, requireContext(), 2);
        barSet.setDrawValues(false);
        LineDataSet lineSet = new LineDataSet(line, "累计视频");
        lineSet.setColor(ChartPalette.color(requireContext(), 3));
        lineSet.setLineWidth(2.6f);
        lineSet.setDrawCircles(false);
        lineSet.setMode(LineDataSet.Mode.HORIZONTAL_BEZIER);
        lineSet.setDrawFilled(true);
        lineSet.setFillColor(ChartPalette.color(requireContext(), 3));
        lineSet.setFillAlpha(38);
        lineSet.setDrawValues(false);

        CombinedData data = new CombinedData();
        data.setData(new BarData(barSet));
        data.setData(new LineData(lineSet));
        annualChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        annualChart.getXAxis().setLabelCount(axisLabelCount(Math.min(8, labels.size())), false);
        annualChart.setData(data);
        annualChart.invalidate();
    }

    /**
     * 网页端「表格联动」原本是五列指标加一张桌面表格。
     * 手机端改成两列摘要 + 每账号一张横向信息卡，保留全部关键字段且不产生横向滚动。
     */
    private void renderTableSync(DataModels.Dataset dataset) {
        if (syncSummaryGrid == null || syncAccountList == null) return;
        syncSummaryGrid.removeAllViews();
        syncAccountList.removeAllViews();

        DataModels.TableSync sync = dataset.data.table_sync;
        if (sync == null) sync = new DataModels.TableSync();
        int records = sync.record_count > 0 ? sync.record_count : dataset.data.videos.size();
        String completeness = sync.field_completeness > 0
                ? String.format(java.util.Locale.CHINA, "%.1f%%",
                sync.field_completeness * 100d) : "—";
        String[][] metrics = {
                {"表格记录", String.valueOf(records)},
                {"字段完整率", completeness},
                {"最长断更", sync.max_gap_days > 0
                        ? String.format(java.util.Locale.CHINA, "%d 天", sync.max_gap_days) : "—"},
                {"平均间隔", sync.avg_gap_days > 0
                        ? String.format(java.util.Locale.CHINA, "%.1f 天", sync.avg_gap_days) : "—"},
                {"同步时间", cleanLabel(sync.generated_at, dataset.data.docx_version)},
                {"数据来源", sync.sources == null || sync.sources.isEmpty()
                        ? "表格快照" : sync.sources.size() + " 张总表"}
        };
        for (int i = 0; i < metrics.length; i += 2) {
            addKpiRow(syncSummaryGrid, metrics[i], i + 1 < metrics.length ? metrics[i + 1] : null);
        }

        if (sync.accounts != null && !sync.accounts.isEmpty()) {
            for (DataModels.TableAccount account : sync.accounts) {
                View card = LayoutInflater.from(requireContext())
                        .inflate(R.layout.item_insight, syncAccountList, false);
                TextView title = card.findViewById(R.id.title);
                TextView body = card.findViewById(R.id.body);
                title.setText(accountLabel(account.account));
                body.setText(account.record_count + " 条 · "
                        + cleanLabel(account.first_date, "—") + " 至 "
                        + cleanLabel(account.last_date, "—")
                        + "\n最长 " + account.max_gap_days + " 天 · 平均 "
                        + String.format(java.util.Locale.CHINA, "%.1f 天", account.avg_gap_days));
                syncAccountList.addView(card);
            }
        }
        setCardMetric("表格联动", records + " 条 · " + completeness);
    }

    private void renderClock(DataModels.Dataset dataset) {
        int[] hours = new int[24];
        for (DataModels.Video video : dataset.data.videos) {
            if (video.pubdate_iso != null && video.pubdate_iso.length() >= 13) {
                try {
                    hours[Integer.parseInt(video.pubdate_iso.substring(11, 13))]++;
                } catch (Exception ignored) {}
            }
        }
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (int i = 0; i < hours.length; i++) {
            entries.add(new BarEntry(i, hours[i]));
            labels.add(String.valueOf(i));
        }
        int peakHour = maxIndex(hours);
        setCardMetric("发布时钟", peakHour < 0 ? "暂无"
                : String.format(java.util.Locale.CHINA, "%02d:00 · %d 条", peakHour,
                hours[peakHour]));
        BarDataSet set = new BarDataSet(entries, "发布数量");
        ChartStyler.verticalGradient(set, requireContext(), 2);
        set.setDrawValues(false);
        clockChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        clockChart.getXAxis().setLabelCount(axisLabelCount(8), false);
        clockChart.setData(new BarData(set));
        clockChart.invalidate();
    }

    private void renderWeekday(DataModels.Dataset dataset) {
        int[] weekdays = new int[7];
        for (DataModels.Video video : dataset.data.videos) {
            LocalDate date = parseDate(video);
            if (date != null) weekdays[date.getDayOfWeek().getValue() - 1]++;
        }
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        String[] names = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        for (int i = 0; i < weekdays.length; i++) {
            entries.add(new BarEntry(i, weekdays[i]));
            labels.add(names[i]);
        }
        int peakDay = maxIndex(weekdays);
        setCardMetric("星期更新节奏", peakDay < 0 ? "暂无"
                : names[peakDay] + " · " + weekdays[peakDay] + " 条");
        BarDataSet set = new BarDataSet(entries, "更新数量");
        ChartStyler.verticalGradient(set, requireContext(), 1);
        set.setDrawValues(false);
        weekdayChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        weekdayChart.getXAxis().setLabelCount(axisLabelCount(7), false);
        weekdayChart.setData(new BarData(set));
        weekdayChart.invalidate();
    }

    /** 月度分布：1-12 月的投稿热度，对应网页端「月度分布」模块。 */
    private void renderMonth(DataModels.Dataset dataset) {
        int[] months = new int[12];
        for (DataModels.Video video : dataset.data.videos) {
            LocalDate date = parseDate(video);
            if (date != null) months[date.getMonthValue() - 1]++;
        }
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (int i = 0; i < months.length; i++) {
            entries.add(new BarEntry(i, months[i]));
            labels.add((i + 1) + "月");
        }
        int peakMonth = maxIndex(months);
        setCardMetric("月度投稿分布", peakMonth < 0 ? "暂无"
                : (peakMonth + 1) + " 月 · " + months[peakMonth] + " 条");
        BarDataSet set = new BarDataSet(entries, "投稿数量");
        ChartStyler.verticalGradient(set, requireContext(), 2);
        set.setDrawValues(false);
        monthChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        monthChart.getXAxis().setLabelCount(axisLabelCount(6), false);
        monthChart.setData(new BarData(set));
        monthChart.invalidate();
    }

    /** 投稿间隔分层：把相邻投稿间隔归纳成四档，对应网页端「间隔等级分布」。 */
    private void renderGapBands(DataModels.Dataset dataset) {
        TreeMap<String, Integer> bands = new TreeMap<>();
        bands.put("≤7天", 0);
        bands.put("≤30天", 0);
        bands.put("≤90天", 0);
        bands.put(">90天", 0);
        Map<String, LocalDate> lastDate = new HashMap<>();
        List<DataModels.Video> ordered = sortByDateAscending(dataset.data.videos);
        for (DataModels.Video video : ordered) {
            LocalDate date = parseDate(video);
            if (date == null) continue;
            String account = video.account == null ? "" : video.account;
            LocalDate previous = lastDate.get(account);
            if (previous != null) {
                long days = ChronoUnit.DAYS.between(previous, date);
                String band = days <= 7 ? "≤7天" : days <= 30 ? "≤30天" : days <= 90 ? "≤90天" : ">90天";
                bands.merge(band, 1, Integer::sum);
            }
            lastDate.put(account, date);
        }
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int index = 0;
        Map.Entry<String, Integer> peakBand = null;
        for (Map.Entry<String, Integer> entry : bands.entrySet()) {
            entries.add(new BarEntry(index, entry.getValue()));
            labels.add(entry.getKey() + "  " + entry.getValue());
            if (peakBand == null || entry.getValue() > peakBand.getValue()) peakBand = entry;
            index++;
        }
        setCardMetric("投稿间隔分层", peakBand == null ? "暂无"
                : peakBand.getKey() + " · " + peakBand.getValue() + " 次");
        BarDataSet set = new BarDataSet(entries, "间隔数量");
        ChartStyler.horizontalGradient(set, requireContext(), 3);
        set.setDrawValues(false);
        gapChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        gapChart.getXAxis().setLabelCount(Math.max(2, labels.size()), false);
        gapChart.getAxisLeft().setValueFormatter(numberFormatter());
        gapChart.setData(new BarData(set));
        gapChart.invalidate();
    }

    /** 网页端「数据来源结构」：按每条视频的抓取链路统计记录占比。 */
    private void renderSourceStructure(DataModels.Dataset dataset) {
        if (sourceChart == null || sourceLegend == null) return;
        Map<String, Integer> sources = new LinkedHashMap<>();
        for (DataModels.Video video : dataset.data.videos) {
            sources.merge(cleanLabel(video.table_source, "B站用户视频列表"), 1, Integer::sum);
        }
        List<Map.Entry<String, Integer>> ranked = rank(sources);
        sourceLegend.removeAllViews();
        ChartStyler.pie(sourceChart, requireContext());
        if (ranked.isEmpty()) {
            sourceChart.setCenterText("暂无来源数据");
            sourceChart.setData(null);
            sourceChart.invalidate();
            ((TextView) requireView().findViewById(R.id.sourceCardMetric)).setText("暂无");
            return;
        }
        int total = 0;
        for (Map.Entry<String, Integer> entry : ranked) total += entry.getValue();
        List<PieEntry> entries = new ArrayList<>();
        int colorIndex = 0;
        for (Map.Entry<String, Integer> entry : ranked) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
            double percent = entry.getValue() * 100d / Math.max(1, total);
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            int spacing = dimenPx(8);
            row.setPadding(spacing, spacing / 2, spacing, spacing / 2);
            View swatch = new View(requireContext());
            swatch.setBackgroundColor(ChartPalette.color(requireContext(), colorIndex++));
            row.addView(swatch, new LinearLayout.LayoutParams(spacing * 2, spacing * 2));
            TextView text = new TextView(requireContext());
            text.setText(entry.getKey() + " · " + entry.getValue()
                    + String.format(java.util.Locale.CHINA, "（%.1f%%）", percent));
            text.setTextColor(axisColor());
            text.setTextSize(11f);
            text.setMaxLines(2);
            LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            textParams.setMarginStart(spacing);
            row.addView(text, textParams);
            sourceLegend.addView(row);
        }
        sourceChart.setCenterText("来源\n" + ranked.size() + " 条链路");
        PieDataSet set = new PieDataSet(entries, "");
        ChartStyler.pieColors(set, requireContext());
        PieData data = new PieData(set);
        data.setDrawValues(false);
        sourceChart.setData(data);
        sourceChart.invalidate();
        ((TextView) requireView().findViewById(R.id.sourceCardMetric))
                .setText(ranked.size() + " 条来源链路");
    }

    /** 时长 × 点赞率：按 2 分钟以内的短、中、长、超长区间统计平均点赞率。 */
    private void renderDuration(DataModels.Dataset dataset) {
        String[] names = {"≤2分", "2-10分", "10-30分", ">30分"};
        double[] likeRate = new double[4];
        int[] counts = new int[4];
        for (DataModels.Video video : dataset.data.videos) {
            if (video.view <= 0) continue;
            double seconds = video.duration_seconds;
            int bucket = seconds <= 120 ? 0 : seconds <= 600 ? 1 : seconds <= 1800 ? 2 : 3;
            likeRate[bucket] += video.like / video.view;
            counts[bucket]++;
        }
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int bestBucket = -1;
        double bestRate = -1;
        for (int i = 0; i < names.length; i++) {
            double average = counts[i] == 0 ? 0 : likeRate[i] / counts[i] * 100;
            entries.add(new BarEntry(i, (float) average));
            labels.add(names[i] + " · " + counts[i]);
            if (average > bestRate) {
                bestRate = average;
                bestBucket = i;
            }
        }
        setCardMetric("时长 × 点赞率", bestBucket < 0 ? "暂无"
                : names[bestBucket] + " · " + UiUtils.percent(bestRate));
        BarDataSet set = new BarDataSet(entries, "平均点赞率");
        ChartStyler.verticalGradient(set, requireContext(), 0);
        set.setDrawValues(false);
        durationChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        durationChart.getXAxis().setLabelCount(Math.max(2, labels.size()), false);
        durationChart.getAxisLeft().setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
            @Override public String getFormattedValue(float value) {
                return String.format(java.util.Locale.CHINA, "%.1f%%", value);
            }
        });
        durationChart.setData(new BarData(set));
        durationChart.invalidate();
        renderRhythmDetails(dataset);
    }

    /** 网页端「节奏」章节的补充分析：年度平均间隔、断更排行、类型平均间隔。 */
    private void renderRhythmDetails(DataModels.Dataset dataset) {
        rhythmExtraCards.removeAllViews();

        // 年度平均间隔：每一年投稿距上一次投稿的天数均值。
        TreeMap<Integer, List<Double>> gapsByYear = new TreeMap<>();
        List<DataModels.Video> ordered = sortByDateAscending(dataset.data.videos);
        LocalDate previous = null;
        for (DataModels.Video video : ordered) {
            LocalDate date = parseDate(video);
            if (date == null) continue;
            if (previous != null) {
                long days = ChronoUnit.DAYS.between(previous, date);
                if (days >= 0) gapsByYear.computeIfAbsent(date.getYear(), key -> new ArrayList<>())
                        .add((double) days);
            }
            previous = date;
        }
        BarChart interval = new BarChart(requireContext());
        ChartStyler.bar(interval, requireContext());
        List<BarEntry> intervalEntries = new ArrayList<>();
        List<String> intervalLabels = new ArrayList<>();
        int index = 0;
        for (Map.Entry<Integer, List<Double>> entry : gapsByYear.entrySet()) {
            double sum = 0;
            for (double value : entry.getValue()) sum += value;
            intervalEntries.add(new BarEntry(index++, (float) (sum / entry.getValue().size())));
            intervalLabels.add(String.valueOf(entry.getKey()));
        }
        BarDataSet intervalSet = new BarDataSet(intervalEntries, "平均间隔");
        ChartStyler.verticalGradient(intervalSet, requireContext(), 1);
        interval.getXAxis().setValueFormatter(new IndexAxisValueFormatter(intervalLabels));
        interval.getXAxis().setLabelCount(axisLabelCount(Math.min(6, intervalLabels.size())), false);
        interval.setData(new BarData(intervalSet));
        addGeneratedCard(rhythmExtraCards, "年度投稿间隔", intervalEntries.isEmpty() ? "暂无"
                : "最近 " + intervalLabels.get(intervalLabels.size() - 1) + " 年",
                "每年相邻投稿之间的平均间隔（天），观察更新稳定性。", interval,
                dimenPx(190));

        // 断更排行：按同账号相邻间隔取前 8，点按打开对应视频。
        Map<String, LocalDate> last = new HashMap<>();
        List<DataModels.Video> gapVideos = new ArrayList<>();
        List<Double> gapValues = new ArrayList<>();
        for (DataModels.Video video : ordered) {
            LocalDate date = parseDate(video);
            if (date == null) continue;
            String account = video.account == null ? "" : video.account;
            LocalDate prev = last.get(account);
            if (prev != null) {
                long days = ChronoUnit.DAYS.between(prev, date);
                if (days > 0) {
                    gapVideos.add(video);
                    gapValues.add((double) days);
                }
            }
            last.put(account, date);
        }
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < gapValues.size(); i++) order.add(i);
        order.sort((a, b) -> Double.compare(gapValues.get(b), gapValues.get(a)));
        com.github.mikephil.charting.charts.HorizontalBarChart gapRank =
                new com.github.mikephil.charting.charts.HorizontalBarChart(requireContext());
        ChartStyler.horizontalBar(gapRank, requireContext());
        List<BarEntry> gapEntries = new ArrayList<>();
        List<String> gapLabels = new ArrayList<>();
        for (int i = Math.min(8, order.size()) - 1; i >= 0; i--) {
            int sourceIndex = order.get(i);
            DataModels.Video video = gapVideos.get(sourceIndex);
            gapEntries.add(new BarEntry(gapLabels.size(), gapValues.get(sourceIndex).floatValue(),
                    video.bvid));
            gapLabels.add(shortText(video.title, 10) + "  "
                    + Math.round(gapValues.get(sourceIndex)) + "天");
        }
        BarDataSet gapSet = new BarDataSet(gapEntries, "间隔天数");
        ChartStyler.horizontalGradient(gapSet, requireContext(), 2);
        gapRank.getXAxis().setValueFormatter(new IndexAxisValueFormatter(gapLabels));
        gapRank.getXAxis().setLabelCount(Math.max(2, gapLabels.size()), false);
        gapRank.getXAxis().setTextSize(9f);
        gapRank.setData(new BarData(gapSet));
        gapRank.setOnChartValueSelectedListener(new com.github.mikephil.charting.listener.OnChartValueSelectedListener() {
            @Override public void onValueSelected(Entry entry,
                                                  com.github.mikephil.charting.highlight.Highlight highlight) {
                if (entry.getData() instanceof String) {
                    VideoDetailActivity.open(RankingsFragment.this, (String) entry.getData());
                }
            }
            @Override public void onNothingSelected() {}
        });
        addGeneratedCard(rhythmExtraCards, "断更周期排行",
                gapValues.isEmpty() ? "暂无" : Math.round(gapValues.get(order.get(0))) + " 天",
                "同账号相邻投稿间隔最大的 Top 8，点按查看视频时间点。", gapRank,
                dimenPx(220));

        // 类型 × 平均间隔
        Map<String, List<Double>> gapsByType = new LinkedHashMap<>();
        Map<String, LocalDate> byTypeLast = new HashMap<>();
        for (DataModels.Video video : ordered) {
            LocalDate date = parseDate(video);
            if (date == null) continue;
            String type = cleanLabel(video.type, "未标注");
            LocalDate prev = byTypeLast.get(type);
            if (prev != null) {
                long days = ChronoUnit.DAYS.between(prev, date);
                if (days >= 0) gapsByType.computeIfAbsent(type, key -> new ArrayList<>())
                        .add((double) days);
            }
            byTypeLast.put(type, date);
        }
        List<Map.Entry<String, List<Double>>> typeGaps = new ArrayList<>(gapsByType.entrySet());
        typeGaps.sort((a, b) -> Double.compare(average(b.getValue()), average(a.getValue())));
        com.github.mikephil.charting.charts.HorizontalBarChart typeGap =
                new com.github.mikephil.charting.charts.HorizontalBarChart(requireContext());
        ChartStyler.horizontalBar(typeGap, requireContext());
        List<BarEntry> typeGapEntries = new ArrayList<>();
        List<String> typeGapLabels = new ArrayList<>();
        int shown = 0;
        for (Map.Entry<String, List<Double>> entry : typeGaps) {
            if (shown++ >= 8) break;
            typeGapEntries.add(new BarEntry(typeGapLabels.size(), (float) average(entry.getValue())));
            typeGapLabels.add(entry.getKey() + "  "
                    + String.format(java.util.Locale.CHINA, "%.0f天", average(entry.getValue())));
        }
        BarDataSet typeGapSet = new BarDataSet(typeGapEntries, "类型平均间隔");
        ChartStyler.horizontalGradient(typeGapSet, requireContext(), 3);
        typeGap.getXAxis().setValueFormatter(new IndexAxisValueFormatter(typeGapLabels));
        typeGap.getXAxis().setLabelCount(Math.max(2, typeGapLabels.size()), false);
        typeGap.getXAxis().setTextSize(9f);
        typeGap.setData(new BarData(typeGapSet));
        addGeneratedCard(rhythmExtraCards, "类型 × 平均间隔",
                typeGapEntries.isEmpty() ? "暂无" : shortText(typeGapLabels.get(0), 16),
                "按内容类型观察更新间隔，帮助判断哪些类型更常出现。", typeGap,
                dimenPx(220));
    }

    /**
     * 字幕规模累积曲线：按时间顺序累计字幕行与字符数，对应网页端的「字幕规模累积曲线」。
     * 两条折线共用横轴（投稿序号），纵轴用「万 / 亿」压缩。
     */
    private void renderCumulative(DataModels.Dataset dataset) {
        if (cumulativeChart == null) return;
        double totalLines = renderCumulativeChart(cumulativeChart, dataset.data.videos);
        setCardMetric("字幕规模累积", totalLines <= 0 ? "暂无"
                : UiUtils.number(requireContext(), totalLines) + " 行");
    }

    /**
     * 节拍与总览共用同一套累计口径。返回值是累计字幕行，便于卡头直接展示总量。
     * 两次渲染使用各自独立的图表实例，避免总览与节奏分区互相覆盖数据。
     */
    private double renderCumulativeChart(
            com.github.mikephil.charting.charts.LineChart chart,
            List<DataModels.Video> videos) {
        List<DataModels.Video> ordered = sortByDateAscending(videos);
        if (ordered.isEmpty()) {
            chart.clear();
            chart.setNoDataText("暂无字幕数据");
            return 0;
        }
        List<Entry> lines = new ArrayList<>();
        List<Entry> chars = new ArrayList<>();
        double totalLines = 0;
        double totalChars = 0;
        int index = 0;
        for (DataModels.Video video : ordered) {
            totalLines += video.sub_lines;
            totalChars += video.sub_chars;
            lines.add(new Entry(index, (float) totalLines));
            chars.add(new Entry(index, (float) totalChars));
            index++;
        }
        LineDataSet lineSet = new LineDataSet(lines, "累计字幕行");
        lineSet.setColor(ChartPalette.color(requireContext(), 3));
        lineSet.setLineWidth(2.6f);
        lineSet.setDrawCircles(false);
        lineSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        lineSet.setDrawFilled(true);
        lineSet.setFillColor(ChartPalette.color(requireContext(), 3));
        lineSet.setFillAlpha(42);
        lineSet.setDrawValues(false);

        LineDataSet charSet = new LineDataSet(chars, "累计字符");
        charSet.setColor(ChartPalette.color(requireContext(), 2));
        charSet.setLineWidth(2f);
        charSet.setDrawCircles(false);
        charSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        charSet.enableDashedLine(8f, 6f, 0f);
        charSet.setDrawValues(false);
        // 字符数与字幕行数量级相差很大，放到右轴，避免把折线压成一条直线（网页端同样是双轴）。
        charSet.setAxisDependency(com.github.mikephil.charting.components.YAxis.AxisDependency.RIGHT);

        com.github.mikephil.charting.components.YAxis rightAxis = chart.getAxisRight();
        rightAxis.setEnabled(true);
        rightAxis.setDrawAxisLine(false);
        rightAxis.setDrawGridLines(false);
        rightAxis.setTextColor(ChartStyler.muted(requireContext()));
        rightAxis.setTextSize(10f);
        rightAxis.setValueFormatter(ChartStyler.compactNumber(requireContext()));

        chart.getXAxis().setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
            @Override public String getFormattedValue(float value) {
                int position = (int) value;
                if (position < 0 || position >= ordered.size()) return "";
                // 完整日期在手机宽度下必然重叠，这里只显示「年-月」。
                String date = ordered.get(position).date;
                return date.length() >= 7 ? date.substring(0, 7) : date;
            }
        });
        // 日期字符串较长，标签只保留 3 个，避免在手机宽度下相互重叠。
        chart.getXAxis().setLabelCount(3, false);
        chart.setExtraOffsets(8f, 22f, 12f, 8f);
        chart.setData(new LineData(lineSet, charSet));
        chart.setContentDescription("字幕规模累积曲线，累计字幕 "
                + UiUtils.number(requireContext(), totalLines) + " 行");
        chart.invalidate();
        return totalLines;
    }

    /**
     * 类型形态雷达：取投稿数前 5 的类型，用「平均字幕行 / 平均字符 / 视频数 /
     * 长字幕占比 / 账号多样性」五个维度刻画各自形态，对应网页端的「类型形态雷达」。
     */
    private void renderRadar(DataModels.Dataset dataset) {
        if (radarChart == null) return;
        List<DataModels.Video> videos = dataset.data.videos;
        Map<String, List<DataModels.Video>> byType = new LinkedHashMap<>();
        for (DataModels.Video video : videos) {
            String type = video.type == null || video.type.isEmpty() ? "未标注" : video.type;
            byType.computeIfAbsent(type, key -> new ArrayList<>()).add(video);
        }
        List<Map.Entry<String, List<DataModels.Video>>> ranked = new ArrayList<>(byType.entrySet());
        ranked.sort((a, b) -> Integer.compare(b.getValue().size(), a.getValue().size()));
        if (ranked.size() < 2) {
            radarChart.clear();
            radarChart.setNoDataText("暂无足够的类型数据");
            setCardMetric("类型形态雷达", "暂无");
            return;
        }
        ranked = ranked.subList(0, Math.min(5, ranked.size()));
        setCardMetric("类型形态雷达", ranked.size() + " 类型 · 5 维度");

        // 五个维度的分母分别归一化，否则量纲差距过大时雷达图会被单维拉扁。
        double maxLines = 0, maxChars = 0, maxCount = 0;
        for (Map.Entry<String, List<DataModels.Video>> entry : ranked) {
            List<DataModels.Video> group = entry.getValue();
            double avgLines = average(group, true);
            double avgChars = average(group, false);
            maxLines = Math.max(maxLines, avgLines);
            maxChars = Math.max(maxChars, avgChars);
            maxCount = Math.max(maxCount, group.size());
        }
        String[] indicators = {"平均字幕行", "平均字符", "视频数", "长字幕占比", "账号多样性"};
        radarChart.getXAxis().setValueFormatter(new com.github.mikephil.charting.formatter.IndexAxisValueFormatter(indicators));
        radarChart.getXAxis().setLabelCount(indicators.length);
        radarChart.getYAxis().setAxisMaximum(100f);
        radarChart.getYAxis().setAxisMinimum(0f);

        RadarData data = new RadarData();
        radarLegend.removeAllViews();
        int colorIndex = 0;
        for (Map.Entry<String, List<DataModels.Video>> entry : ranked) {
            List<DataModels.Video> group = entry.getValue();
            double avgLines = average(group, true);
            double avgChars = average(group, false);
            Set<String> accounts = new HashSet<>();
            int longCount = 0;
            for (DataModels.Video video : group) {
                accounts.add(video.account);
                if (video.sub_lines >= 1000) longCount++;
            }
            List<RadarEntry> entries = new ArrayList<>();
            entries.add(new RadarEntry((float) (maxLines <= 0 ? 0 : avgLines / maxLines * 100)));
            entries.add(new RadarEntry((float) (maxChars <= 0 ? 0 : avgChars / maxChars * 100)));
            entries.add(new RadarEntry((float) (maxCount <= 0 ? 0 : group.size() / maxCount * 100)));
            entries.add(new RadarEntry((float) (longCount * 100.0 / group.size())));
            entries.add(new RadarEntry(Math.min(100f, accounts.size() / 2f * 100f)));

            RadarDataSet set = new RadarDataSet(entries, entry.getKey());
            int color = ChartPalette.color(requireContext(), colorIndex++);
            set.setColor(color);
            set.setLineWidth(2.2f);
            set.setDrawFilled(true);
            set.setFillColor(color);
            set.setFillAlpha(38);
            set.setDrawValues(false);
            set.setDrawHighlightCircleEnabled(true);
            data.addDataSet(set);
            radarLegend.addView(legendRow(entry.getKey() + " · " + group.size() + " 条",
                    ChartPalette.color(requireContext(), colorIndex - 1)));
        }
        radarChart.setData(data);
        radarChart.invalidate();
    }

    private double average(List<DataModels.Video> group, boolean lines) {
        if (group.isEmpty()) return 0;
        double total = 0;
        for (DataModels.Video video : group) total += lines ? video.sub_lines : video.sub_chars;
        return total / group.size();
    }

    private double average(List<Double> values) {
        if (values == null || values.isEmpty()) return 0;
        double total = 0;
        for (double value : values) total += value;
        return total / values.size();
    }

    /** 自绘图例行：左侧色块 + 右侧说明文字，饼图与雷达图共用。 */
    private View legendRow(String text, int color) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        int spacing = (int) (8 * getResources().getDisplayMetrics().density);
        row.setPadding(spacing, spacing / 2, spacing, spacing / 2);
        View swatch = new View(requireContext());
        swatch.setBackgroundColor(color);
        row.addView(swatch, new LinearLayout.LayoutParams(spacing * 2, spacing * 2));
        TextView label = new TextView(requireContext());
        label.setText(text);
        label.setTextColor(axisColor());
        label.setTextSize(12f);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        params.setMarginStart(spacing);
        row.addView(label, params);
        return row;
    }

    /**
     * 发布时段 × 星期热力：行是周一到周日、列是 0–23 点，颜色深浅代表该时段投稿数。
     * 对应网页端的「发布时段 × 星期矩阵」。手机端屏幕窄，列标签每 3 小时显示一次。
     */
    private void renderPubWeekdayHeatmap(DataModels.Dataset dataset) {
        if (pubWeekdayHeatmap == null) return;
        int[][] grid = new int[7][24];
        for (DataModels.Video video : dataset.data.videos) {
            String iso = video.pubdate_iso;
            if (iso == null || iso.length() < 13) continue;
            int hour;
            try { hour = Integer.parseInt(iso.substring(11, 13)); } catch (Exception e) { continue; }
            if (hour < 0 || hour > 23) continue;
            LocalDate date = parseDate(video);
            if (date == null) continue;
            grid[date.getDayOfWeek().getValue() - 1][hour]++;
        }
        List<com.aigooz.encyclopediaapp.chart.HeatmapView.Cell> cells = new ArrayList<>();
        for (int row = 0; row < 7; row++) {
            for (int hour = 0; hour < 24; hour++) {
                if (grid[row][hour] > 0) {
                    cells.add(new com.aigooz.encyclopediaapp.chart.HeatmapView.Cell(
                            row, hour, grid[row][hour], String.valueOf(grid[row][hour])));
                }
            }
        }
        String[] rows = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        int bestHour = -1;
        int bestCount = -1;
        for (int hour = 0; hour < 24; hour++) {
            int count = 0;
            for (int row = 0; row < 7; row++) count += grid[row][hour];
            if (count > bestCount) {
                bestCount = count;
                bestHour = hour;
            }
        }
        setCardMetric("发布时段 × 星期热力", bestHour < 0 ? "暂无"
                : String.format(java.util.Locale.CHINA, "%02d:00 · %d 条", bestHour, bestCount));
        String[] columns = new String[24];
        boolean[] visible = new boolean[24];
        for (int i = 0; i < 24; i++) {
            columns[i] = i + "时";
            visible[i] = i % 3 == 0;
        }
        pubWeekdayHeatmap.setData(cells, rows, columns, visible);
        pubWeekdayHeatmap.applyThemeColors(
                ContextCompat.getColor(requireContext(), R.color.heatmap_empty),
                ContextCompat.getColor(requireContext(), R.color.chart_purple),
                ContextCompat.getColor(requireContext(), R.color.chart_pink),
                ContextCompat.getColor(requireContext(), R.color.text_secondary));
    }

    /**
     * 最近一年投稿日历：以「周 × 星期」铺开的全年热力，对应网页端的日历热力图。
     * 列是一年中的第几周，行是周一到周日。
     */
    private void renderCalendarHeatmap(DataModels.Dataset dataset) {
        if (calendarHeatmap == null) return;
        LocalDate latest = null;
        Map<LocalDate, Integer> counts = new HashMap<>();
        for (DataModels.Video video : dataset.data.videos) {
            LocalDate date = parseDate(video);
            if (date == null) continue;
            counts.merge(date, 1, Integer::sum);
            if (latest == null || date.isAfter(latest)) latest = date;
        }
        if (latest == null) {
            calendarHeatmap.setData(new ArrayList<>(), new String[0], new String[0]);
            setCardMetric("最近一年投稿日历", "暂无");
            return;
        }
        setCardMetric("最近一年投稿日历", latest + " · " + counts.size() + " 天");
        LocalDate start = latest.minusDays(363);
        // 对齐到周一起始，避免第一列只有半截。
        start = start.minusDays(start.getDayOfWeek().getValue() - 1L);
        int totalWeeks = (int) ChronoUnit.WEEKS.between(start, latest) + 1;
        List<com.aigooz.encyclopediaapp.chart.HeatmapView.Cell> cells = new ArrayList<>();
        for (Map.Entry<LocalDate, Integer> entry : counts.entrySet()) {
            LocalDate date = entry.getKey();
            if (date.isBefore(start) || date.isAfter(latest)) continue;
            int week = (int) ChronoUnit.WEEKS.between(start, date);
            int weekday = date.getDayOfWeek().getValue() - 1;
            cells.add(new com.aigooz.encyclopediaapp.chart.HeatmapView.Cell(
                    weekday, week, entry.getValue(), ""));
        }
        String[] rows = {"一", "二", "三", "四", "五", "六", "日"};
        String[] columns = new String[totalWeeks];
        boolean[] visible = new boolean[totalWeeks];
        for (int i = 0; i < totalWeeks; i++) {
            LocalDate weekStart = start.plusWeeks(i);
            // 每月初标注一次月份，其余留空，避免 52 个列标签挤成一团。
            boolean monthStart = weekStart.getDayOfMonth() <= 7;
            columns[i] = monthStart ? (weekStart.getMonthValue() + "月") : "";
            visible[i] = monthStart;
        }
        calendarHeatmap.setData(cells, rows, columns, visible);
        // 日历有 52 列，行标签留白越窄越好，把宽度让给格子。
        calendarHeatmap.setRowLabelWidthDp(20f);
        calendarHeatmap.applyThemeColors(
                ContextCompat.getColor(requireContext(), R.color.heatmap_empty),
                ContextCompat.getColor(requireContext(), R.color.chart_purple),
                ContextCompat.getColor(requireContext(), R.color.chart_amber),
                ContextCompat.getColor(requireContext(), R.color.text_secondary));
    }

    /** 热度分区：互动构成、年度播放趋势、类型播放贡献与播放 × 点赞率散点。 */
    private void renderHeat(DataModels.Dataset dataset) {
        double[] sums = new double[6];
        for (DataModels.Video video : dataset.data.videos) {
            sums[0] += video.like; sums[1] += video.coin; sums[2] += video.favorite;
            sums[3] += video.share; sums[4] += video.reply; sums[5] += video.danmaku;
        }
        String[] names = {"点赞", "投币", "收藏", "分享", "评论", "弹幕"};
        List<PieEntry> pieEntries = new ArrayList<>();
        engageLegend.removeAllViews();
        double total = 0;
        for (double value : sums) total += value;
        setCardMetric("互动构成", UiUtils.number(requireContext(), total));
        int colorIndex = 0;
        for (int i = 0; i < names.length; i++) {
            pieEntries.add(new PieEntry((float) sums[i], names[i]));
            double percent = total <= 0 ? 0 : sums[i] / total * 100;
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            int spacing = (int) (8 * getResources().getDisplayMetrics().density);
            row.setPadding(spacing, spacing / 2, spacing, spacing / 2);
            View swatch = new View(requireContext());
            swatch.setBackgroundColor(ChartPalette.color(requireContext(), colorIndex++));
            row.addView(swatch, new LinearLayout.LayoutParams(spacing * 2, spacing * 2));
            TextView text = new TextView(requireContext());
            text.setText(names[i] + " · " + UiUtils.number(requireContext(), sums[i])
                    + String.format(java.util.Locale.CHINA, "（%.1f%%）", percent));
            text.setTextColor(axisColor());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            params.setMarginStart(spacing);
            row.addView(text, params);
            engageLegend.addView(row);
        }
        if (total <= 0) {
            engageChart.setCenterText("暂无互动数据");
            engageChart.setData(null);
        } else {
            engageChart.setCenterText("互动\n" + UiUtils.number(requireContext(), total));
            PieDataSet set = new PieDataSet(pieEntries, "");
            ChartStyler.pieColors(set, requireContext());
            PieData data = new PieData(set);
            data.setDrawValues(false);
            engageChart.setData(data);
        }
        engageChart.invalidate();

        // 年度播放趋势
        TreeMap<Integer, Double> yearViews = new TreeMap<>();
        for (DataModels.Video video : dataset.data.videos) {
            LocalDate date = parseDate(video);
            if (date != null) yearViews.merge(date.getYear(), video.view, Double::sum);
        }
        List<BarEntry> yearEntries = new ArrayList<>();
        List<String> yearLabels = new ArrayList<>();
        int yearIndex = 0;
        for (Map.Entry<Integer, Double> entry : yearViews.entrySet()) {
            yearEntries.add(new BarEntry(yearIndex++, entry.getValue().floatValue()));
            yearLabels.add(String.valueOf(entry.getKey()));
        }
        BarDataSet yearSet = new BarDataSet(yearEntries, "年度播放");
        ChartStyler.verticalGradient(yearSet, requireContext(), 2);
        yearSet.setDrawValues(false);
        yearViewsChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(yearLabels));
        yearViewsChart.getXAxis().setLabelCount(axisLabelCount(Math.min(8, Math.max(2, yearLabels.size()))), false);
        yearViewsChart.setData(new BarData(yearSet));
        yearViewsChart.invalidate();
        double totalViews = 0;
        for (double value : yearViews.values()) totalViews += value;
        setCardMetric("年度播放趋势", UiUtils.number(requireContext(), totalViews));

        // 类型播放贡献
        Map<String, Double> typeViews = new LinkedHashMap<>();
        for (DataModels.Video video : dataset.data.videos) {
            String type = video.type == null || video.type.isEmpty() ? "未标注" : video.type;
            typeViews.merge(type, video.view, Double::sum);
        }
        List<Map.Entry<String, Double>> rankedTypes = new ArrayList<>(typeViews.entrySet());
        rankedTypes.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        List<BarEntry> typeEntries = new ArrayList<>();
        List<String> typeLabels = new ArrayList<>();
        int shown = 0;
        for (Map.Entry<String, Double> entry : rankedTypes) {
            if (shown++ >= 6) break;
            typeEntries.add(new BarEntry(typeLabels.size(), entry.getValue().floatValue()));
            typeLabels.add(entry.getKey() + "  " + UiUtils.number(requireContext(), entry.getValue()));
        }
        BarDataSet typeSet = new BarDataSet(typeEntries, "类型播放");
        ChartStyler.horizontalGradient(typeSet, requireContext(), 6);
        typeSet.setDrawValues(false);
        typeViewsChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(typeLabels));
        typeViewsChart.getXAxis().setLabelCount(Math.max(2, typeLabels.size()), false);
        typeViewsChart.getAxisLeft().setValueFormatter(numberFormatter());
        typeViewsChart.setData(new BarData(typeSet));
        typeViewsChart.invalidate();
        setCardMetric("类型播放贡献", rankedTypes.isEmpty() ? "暂无"
                : rankedTypes.get(0).getKey() + " · "
                + UiUtils.number(requireContext(), rankedTypes.get(0).getValue()));

        // 播放量 × 点赞率散点（横轴为对数播放量，纵轴为点赞率）
        List<Entry> points = new ArrayList<>();
        for (DataModels.Video video : dataset.data.videos) {
            if (video.view <= 0) continue;
            double logViews = Math.log10(Math.max(1, video.view));
            double likeRate = video.like / video.view * 100;
            points.add(new Entry((float) logViews, (float) likeRate));
        }
        if (points.isEmpty()) {
            engageScatterChart.clear();
            engageScatterChart.setNoDataText("暂无足够的播放数据");
        } else {
            ScatterDataSet scatterSet = new ScatterDataSet(points, "视频");
            scatterSet.setColor(ContextCompat.getColor(requireContext(), R.color.purple));
            scatterSet.setScatterShape(ScatterChart.ScatterShape.CIRCLE);
            scatterSet.setScatterShapeSize(11f);
            scatterSet.setDrawValues(false);
            ScatterData scatterData = new ScatterData(scatterSet);
            engageScatterChart.getXAxis().setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
                @Override public String getFormattedValue(float value) {
                    return UiUtils.number(requireContext(), Math.pow(10, value));
                }
            });
            // 对数轴使用较少的刻度，避免“万/亿”文字在 360dp 宽度上互相覆盖。
            engageScatterChart.getXAxis().setLabelCount(axisLabelCount(3), false);
            engageScatterChart.getXAxis().setGranularity(0.5f);
            engageScatterChart.getXAxis().setGranularityEnabled(true);
            engageScatterChart.getAxisLeft().setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
                @Override public String getFormattedValue(float value) {
                    return String.format(java.util.Locale.CHINA, "%.1f%%", value);
                }
            });
            engageScatterChart.setData(scatterData);
            engageScatterChart.invalidate();
            setCardMetric("播放量 × 点赞率", points.size() + " 个样本");
        }
        renderEngageDetails(dataset);
    }

    /** 播放榜等网页端热度模块的补充项，进入热度分区时才构建。 */
    private void renderEngageDetails(DataModels.Dataset dataset) {
        heatExtraCards.removeAllViews();
        List<DataModels.Video> ranked = new ArrayList<>(dataset.data.videos);
        ranked.sort((a, b) -> Double.compare(b.view, a.view));
        ranked = ranked.subList(0, Math.min(15, ranked.size()));
        com.github.mikephil.charting.charts.HorizontalBarChart topChart =
                new com.github.mikephil.charting.charts.HorizontalBarChart(requireContext());
        ChartStyler.horizontalBar(topChart, requireContext());
        List<BarEntry> topEntries = new ArrayList<>();
        List<String> topLabels = new ArrayList<>();
        for (int i = ranked.size() - 1; i >= 0; i--) {
            DataModels.Video video = ranked.get(i);
            topEntries.add(new BarEntry(topLabels.size(), (float) video.view, video.bvid));
            topLabels.add(shortText(video.title, 10) + "  "
                    + UiUtils.number(requireContext(), video.view));
        }
        BarDataSet topSet = new BarDataSet(topEntries, "播放量");
        ChartStyler.horizontalGradient(topSet, requireContext(), 4);
        // 横轴标签已经显示播放量，柱体不再重复绘制完整整数。
        topSet.setDrawValues(false);
        topChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(topLabels));
        topChart.getXAxis().setLabelCount(Math.max(2, topLabels.size()), false);
        topChart.getXAxis().setTextSize(9f);
        topChart.setData(new BarData(topSet));
        topChart.setOnChartValueSelectedListener(new com.github.mikephil.charting.listener.OnChartValueSelectedListener() {
            @Override public void onValueSelected(Entry entry,
                                                  com.github.mikephil.charting.highlight.Highlight highlight) {
                if (entry.getData() instanceof String) {
                    VideoDetailActivity.open(RankingsFragment.this, (String) entry.getData());
                }
            }
            @Override public void onNothingSelected() {}
        });
        addGeneratedCard(heatExtraCards, "TOP 15 · 播放量",
                ranked.isEmpty() ? "暂无" : UiUtils.number(requireContext(), ranked.get(0).view),
                "按当前筛选排序，点按条目直接打开视频详情。", topChart, dimenPx(275));
    }

    private void renderHonors(DataModels.Dataset dataset) {
        honorLegend.removeAllViews();
        honorTimeline.removeAllViews();
        Map<String, Integer> honors = new LinkedHashMap<>();
        int honoredVideos = 0;
        for (DataModels.Video video : dataset.data.videos) {
            if (!video.honors.isEmpty()) honoredVideos++;
            for (DataModels.Honor honor : video.honors) {
                String label = honor.desc == null ? "站内荣誉" : honor.desc;
                if (label.contains("排行榜")) label = "全站排行榜";
                else if (label.contains("每周必看")) label = "每周必看";
                else if (label.contains("热门")) label = "热门收录";
                honors.put(label, honors.getOrDefault(label, 0) + 1);
            }
        }
        setCardMetric("荣誉里程碑", honoredVideos + " 条视频");
        // 荣誉时间线：按时间顺序列出最近获得站内认可的视频（对应网页端里程碑时间线）。
        List<DataModels.Video> withHonors = new ArrayList<>();
        for (DataModels.Video video : dataset.data.videos) {
            if (!video.honors.isEmpty()) withHonors.add(video);
        }
        withHonors.sort((a, b) -> b.date.compareTo(a.date));
        int timelineCount = 0;
        for (DataModels.Video video : withHonors) {
            if (timelineCount++ >= 6) break;
            StringBuilder detail = new StringBuilder();
            for (DataModels.Honor honor : video.honors) {
                if (detail.length() > 0) detail.append(" · ");
                detail.append(honor.desc == null || honor.desc.isEmpty() ? "站内荣誉" : honor.desc);
            }
            addInsight(honorTimeline, video.date + " · " + video.title, detail.toString());
        }
        List<PieEntry> entries = new ArrayList<>();
        int colorIndex = 0;
        for (Map.Entry<String, Integer> entry : honors.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            int spacing = (int) (8 * getResources().getDisplayMetrics().density);
            row.setPadding(spacing, spacing / 2, spacing, spacing / 2);
            View swatch = new View(requireContext());
            swatch.setBackgroundColor(ChartPalette.color(requireContext(), colorIndex++));
            row.addView(swatch, new LinearLayout.LayoutParams(spacing * 2, spacing * 2));
            TextView text = new TextView(requireContext());
            text.setText(entry.getKey() + " · " + entry.getValue());
            text.setTextColor(axisColor());
            LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            textParams.setMarginStart(spacing);
            row.addView(text, textParams);
            honorLegend.addView(row);
        }
        if (entries.isEmpty()) {
            honorChart.setCenterText("暂无荣誉数据");
            honorChart.setData(null);
            honorChart.invalidate();
            return;
        }
        honorChart.setCenterText("荣誉\n" + entries.size() + " 类");
        PieDataSet set = new PieDataSet(entries, "");
        ChartStyler.pieColors(set, requireContext());
        PieData data = new PieData(set);
        data.setDrawValues(false);
        honorChart.setData(data);
        honorChart.invalidate();
    }

    private void renderTags(DataModels.Dataset dataset) {
        tagCloud.setData(new ArrayList<>(), new ArrayList<>());
        tagAffinityContainer.removeAllViews();
        tagExtraCards.removeAllViews();
        keywordNetwork = null;
        keywordYearChart = null;
        keywordYearLegend = null;
        Map<String, Integer> tags = new LinkedHashMap<>();
        for (DataModels.Video video : dataset.data.videos) {
            for (DataModels.Tag tag : video.tags) {
                if (tag.name != null && !tag.name.trim().isEmpty()) {
                    tags.put(tag.name, tags.getOrDefault(tag.name, 0) + 1);
                }
            }
        }
        List<Map.Entry<String, Integer>> ranked = rank(tags);
        if (ranked.isEmpty()) {
            setCardMetric("标签关键词云", "暂无");
            setCardMetric("标签关联 · PMI", "暂无");
            return;
        }
        setCardMetric("标签关键词云", ranked.get(0).getKey() + " · " + ranked.get(0).getValue());
        List<String> tagLabels = new ArrayList<>();
        List<Integer> tagCounts = new ArrayList<>();
        for (int i = 0; i < Math.min(ranked.size(), 36); i++) {
            tagLabels.add(ranked.get(i).getKey());
            tagCounts.add(ranked.get(i).getValue());
        }
        tagCloud.setData(tagLabels, tagCounts);
        renderTagAffinity(dataset, ranked.subList(0, Math.min(24, ranked.size())));
        renderTagMatrix(dataset, ranked.subList(0, Math.min(12, ranked.size())));
        renderKeywordNetwork(dataset);
        renderKeywordEvolution(dataset);
    }

    /**
     * 标签关联热力矩阵：行列都是高频标签，颜色代表 PMI（点互信息）。
     * 对应网页端的「标签关联热力矩阵」，比文字列表更直观地看出哪些标签经常一起出现。
     * 标签名较长，行/列标签各取前 4 个字，避免手机端挤在一起。
     */
    private void renderTagMatrix(DataModels.Dataset dataset, List<Map.Entry<String, Integer>> topTags) {
        if (tagMatrixHeatmap == null) return;
        if (topTags.size() < 4 || dataset.data.videos.isEmpty()) {
            tagMatrixHeatmap.setData(new ArrayList<>(), new String[0], new String[0]);
            return;
        }
        List<String> names = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : topTags) names.add(entry.getKey());
        Set<String> nameSet = new HashSet<>(names);
        Map<String, Integer> pairCounts = new HashMap<>();
        for (DataModels.Video video : dataset.data.videos) {
            List<String> present = new ArrayList<>();
            Set<String> seen = new HashSet<>();
            for (DataModels.Tag tag : video.tags) {
                if (tag.name != null && nameSet.contains(tag.name) && seen.add(tag.name)) present.add(tag.name);
            }
            present.sort(String::compareTo);
            for (int i = 0; i < present.size(); i++) {
                for (int j = i + 1; j < present.size(); j++) {
                    pairCounts.merge(present.get(i) + "\u0000" + present.get(j), 1, Integer::sum);
                }
            }
        }
        Map<String, Integer> tagCounts = tags(dataset);
        int total = dataset.data.videos.size();
        List<com.aigooz.encyclopediaapp.chart.HeatmapView.Cell> cells = new ArrayList<>();
        for (int row = 0; row < names.size(); row++) {
            for (int column = 0; column < names.size(); column++) {
                if (row == column) continue;
                String a = names.get(row);
                String b = names.get(column);
                String key = a.compareTo(b) <= 0 ? a + "\u0000" + b : b + "\u0000" + a;
                int joint = pairCounts.getOrDefault(key, 0);
                if (joint <= 0) continue;
                double pab = joint * 1.0 / total;
                double pa = count(tagCounts, a) * 1.0 / total;
                double pb = count(tagCounts, b) * 1.0 / total;
                double pmi = Math.log(pab / Math.max(1e-12, pa * pb)) / Math.log(2);
                cells.add(new com.aigooz.encyclopediaapp.chart.HeatmapView.Cell(
                        row, column, (float) Math.max(0.1, pmi), ""));
            }
        }
        String[] labels = new String[names.size()];
        for (int i = 0; i < names.size(); i++) {
            String name = names.get(i);
            labels[i] = name.length() <= 4 ? name : name.substring(0, 4);
        }
        tagMatrixHeatmap.setData(cells, labels, labels);
        tagMatrixHeatmap.applyThemeColors(
                ContextCompat.getColor(requireContext(), R.color.heatmap_empty),
                ContextCompat.getColor(requireContext(), R.color.chart_purple),
                ContextCompat.getColor(requireContext(), R.color.chart_amber),
                ContextCompat.getColor(requireContext(), R.color.text_secondary));
    }

    private void renderTagAffinity(DataModels.Dataset dataset, List<Map.Entry<String, Integer>> topTags) {
        Set<String> top = new HashSet<>();
        for (Map.Entry<String, Integer> entry : topTags) top.add(entry.getKey());
        Map<String, Integer> co = new HashMap<>();
        for (DataModels.Video video : dataset.data.videos) {
            List<String> names = new ArrayList<>();
            for (DataModels.Tag tag : video.tags) {
                if (tag.name != null && top.contains(tag.name)) names.add(tag.name);
            }
            names.sort(String::compareTo);
            Set<String> unique = new LinkedHashSet<>(names);
            names = new ArrayList<>(unique);
            for (int i = 0; i < names.size(); i++) {
                for (int j = i + 1; j < names.size(); j++) {
                    String key = names.get(i) + "\u0000" + names.get(j);
                    co.put(key, co.getOrDefault(key, 0) + 1);
                }
            }
        }
        Map<String, Integer> tagCounts = tags(dataset);
        List<Map.Entry<String, Integer>> ranked = rank(co);
        int shown = 0;
        Map.Entry<String, Integer> bestPair = null;
        double bestPmi = -Double.MAX_VALUE;
        for (Map.Entry<String, Integer> entry : ranked) {
            if (entry.getValue() < 2 || shown >= 8) break;
            String[] parts = entry.getKey().split("\u0000");
            double pab = entry.getValue() * 1.0 / dataset.data.videos.size();
            double pa = count(tagCounts, parts[0]) * 1.0 / dataset.data.videos.size();
            double pb = count(tagCounts, parts[1]) * 1.0 / dataset.data.videos.size();
            double pmi = Math.log(pab / Math.max(1e-12, pa * pb)) / Math.log(2);
            addInsight(tagAffinityContainer, parts[0] + " × " + parts[1],
                    "共现 " + entry.getValue() + " 次 · PMI " + String.format(java.util.Locale.CHINA, "%.2f", pmi));
            if (pmi > bestPmi) {
                bestPmi = pmi;
                bestPair = entry;
            }
            shown++;
        }
        if (bestPair != null) {
            String[] parts = bestPair.getKey().split("\u0000");
            setCardMetric("标签关联 · PMI", parts[0] + " × " + parts[1]
                    + " · " + String.format(java.util.Locale.CHINA, "%.2f", bestPmi));
        } else {
            setCardMetric("标签关联 · PMI", "暂无共现");
        }
    }

    /**
     * 关键词关系网络。与网页端相同，从标题提取规则关键词，再按共同出现次数建立边。
     * 手机端只保留 18 个节点，避免文字和触点互相遮挡；点按节点可检索相应视频。
     */
    private void renderKeywordNetwork(DataModels.Dataset dataset) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        Map<String, Set<String>> docs = new LinkedHashMap<>();
        for (DataModels.Video video : dataset.data.videos) {
            Set<String> keywords = titleKeywords(video.title);
            if (keywords.isEmpty()) continue;
            docs.put(video.bvid, keywords);
            for (String keyword : keywords) counts.merge(keyword, 1, Integer::sum);
        }
        List<Map.Entry<String, Integer>> ranked = rank(counts);
        Set<String> top = new LinkedHashSet<>();
        for (int i = 0; i < Math.min(18, ranked.size()); i++) top.add(ranked.get(i).getKey());
        Map<String, Integer> pairs = new LinkedHashMap<>();
        for (Set<String> keywords : docs.values()) {
            List<String> present = new ArrayList<>();
            for (String keyword : keywords) if (top.contains(keyword)) present.add(keyword);
            for (int i = 0; i < present.size(); i++) {
                for (int j = i + 1; j < present.size(); j++) {
                    String a = present.get(i);
                    String b = present.get(j);
                    String key = a.compareTo(b) <= 0 ? a + "\u0000" + b : b + "\u0000" + a;
                    pairs.merge(key, 1, Integer::sum);
                }
            }
        }
        List<KeywordNetworkView.Relationship> edges = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : pairs.entrySet()) {
            if (entry.getValue() < 2) continue;
            String[] parts = entry.getKey().split("\u0000");
            edges.add(new KeywordNetworkView.Relationship(parts[0], parts[1], entry.getValue()));
        }
        KeywordNetworkView network = new KeywordNetworkView(requireContext());
        network.setData(counts, edges);
        network.setOnNodeSelectedListener((keyword, count, relations) ->
                ((MainActivity) requireActivity()).openVideos(null, keyword));
        addGeneratedCard(tagExtraCards, "关键词关系网络", ranked.isEmpty() ? "暂无"
                        : ranked.get(0).getKey() + " · " + edges.size() + " 条关系",
                "标题主题词之间共同出现的连线；点按节点可检索对应内容。", network,
                dimenPx(320));
        keywordNetwork = network;
    }

    /**
     * 标题关键词年度演化：筛选后每年出现该主题的视频占比。
     * 手机端只保留头部 6 个主题，并用可横向滚动图例承载完整名字。
     */
    private void renderKeywordEvolution(DataModels.Dataset dataset) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        Map<Integer, List<Set<String>>> byYear = new TreeMap<>();
        for (DataModels.Video video : dataset.data.videos) {
            Set<String> keywords = titleKeywords(video.title);
            for (String keyword : keywords) counts.merge(keyword, 1, Integer::sum);
            LocalDate date = parseDate(video);
            if (date != null) {
                byYear.computeIfAbsent(date.getYear(), key -> new ArrayList<>()).add(keywords);
            }
        }
        List<Map.Entry<String, Integer>> ranked = rank(counts);
        List<String> keywords = new ArrayList<>();
        for (int i = 0; i < Math.min(6, ranked.size()); i++) keywords.add(ranked.get(i).getKey());
        if (keywords.isEmpty() || byYear.isEmpty()) {
            return;
        }
        LineData lineData = new LineData();
        keywordYearLegend = new LinearLayout(requireContext());
        keywordYearLegend.setOrientation(LinearLayout.VERTICAL);
        int colorIndex = 0;
        for (String keyword : keywords) {
            List<Entry> points = new ArrayList<>();
            int index = 0;
            for (Map.Entry<Integer, List<Set<String>>> year : byYear.entrySet()) {
                int hits = 0;
                for (Set<String> keys : year.getValue()) if (keys.contains(keyword)) hits++;
                float ratio = year.getValue().isEmpty() ? 0f
                        : hits * 100f / year.getValue().size();
                points.add(new Entry(index++, ratio));
            }
            LineDataSet set = new LineDataSet(points, keyword);
            int color = ChartPalette.color(requireContext(), colorIndex++);
            set.setColor(color);
            set.setLineWidth(2.2f);
            set.setDrawCircles(true);
            set.setCircleRadius(2.6f);
            set.setCircleColor(color);
            set.setDrawValues(false);
            set.setMode(LineDataSet.Mode.CUBIC_BEZIER);
            lineData.addDataSet(set);
            keywordYearLegend.addView(legendRow(keyword, color));
        }
        com.github.mikephil.charting.charts.LineChart chart =
                new com.github.mikephil.charting.charts.LineChart(requireContext());
        keywordYearChart = chart;
        ChartStyler.line(chart, requireContext());
        chart.getLegend().setEnabled(false);
        final Map<Integer, Integer> years = new TreeMap<>();
        int idx = 0;
        for (Integer year : byYear.keySet()) years.put(idx++, year);
        chart.getXAxis().setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
            @Override public String getFormattedValue(float value) {
                Integer year = years.get(Math.round(value));
                return year == null ? "" : String.valueOf(year);
            }
        });
        chart.getXAxis().setLabelCount(axisLabelCount(Math.min(7, years.size())), false);
        chart.getAxisLeft().setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
            @Override public String getFormattedValue(float value) {
                return String.format(java.util.Locale.CHINA, "%.0f%%", value);
            }
        });
        chart.setData(lineData);
        LinearLayout chartAndLegend = new LinearLayout(requireContext());
        chartAndLegend.setOrientation(LinearLayout.VERTICAL);
        chartAndLegend.addView(chart, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dimenPx(190)));
        chartAndLegend.addView(keywordYearLegend, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        addGeneratedCard(tagExtraCards, "标题关键词年度演化", keywords.get(0) + " 等 "
                        + keywords.size() + " 个主题",
                "每条折线代表该主题在当年投稿中的占比，图例在下方展开。", chartAndLegend,
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    /** 标题关键词规则与网页端保持一致，供关键词网络与年度演化共用。 */
    private Set<String> titleKeywords(String title) {
        Set<String> result = new LinkedHashSet<>();
        if (title == null) return result;
        String text = title.toLowerCase(java.util.Locale.ROOT);
        for (String[] rule : TITLE_KEYWORD_RULES) {
            if (java.util.regex.Pattern.compile(rule[1]).matcher(text).find()) {
                result.add(rule[0]);
            }
        }
        return result;
    }

    private void renderClusters(DataModels.Dataset dataset) {
        List<DataModels.Video> videos = dataset.data.videos;
        if (videos.isEmpty()) {
            clusterChart.clear();
            clusterChart.setNoDataText("暂无符合条件的视频");
            setCardMetric("内容特征聚类", "暂无");
            return;
        }
        double[][] raw = new double[videos.size()][5];
        for (int i = 0; i < videos.size(); i++) {
            DataModels.Video video = videos.get(i);
            raw[i][0] = Math.log10(1 + video.view);
            raw[i][1] = Math.log10(1 + video.like);
            raw[i][2] = video.interactionRate();
            raw[i][3] = video.duration_seconds > 0 ? video.sub_lines / video.duration_seconds * 100 : 0;
            raw[i][4] = Math.log10(1 + video.duration_seconds);
        }
        double[][] features = standardize(raw);
        int[] assignment = kmeans(features, 4, 14);
        List<List<Entry>> groups = new ArrayList<>();
        for (int i = 0; i < 4; i++) groups.add(new ArrayList<>());
        for (int i = 0; i < features.length; i++) {
            groups.get(assignment[i]).add(new Entry((float) features[i][0], (float) features[i][2]));
        }

        ScatterData data = new ScatterData();
        int[] colors = {ContextCompat.getColor(requireContext(), R.color.blue), ContextCompat.getColor(requireContext(), R.color.mint),
                ContextCompat.getColor(requireContext(), R.color.chart_accent_pink), ContextCompat.getColor(requireContext(), R.color.orange)};
        int labelIndex = 0;
        for (List<Entry> entries : groups) {
            if (entries.isEmpty()) continue;
            ScatterDataSet set = new ScatterDataSet(entries, "内容群体 " + (labelIndex + 1));
            set.setColor(colors[labelIndex % colors.length]);
            set.setScatterShape(ScatterChart.ScatterShape.CIRCLE);
            set.setScatterShapeSize(10f);
            set.setDrawValues(false);
            data.addDataSet(set);
            labelIndex++;
        }
        clusterChart.getXAxis().setGranularity(0.5f);
        clusterChart.getXAxis().setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
            @Override public String getFormattedValue(float value) { return String.format(java.util.Locale.CHINA, "%.1f", value); }
        });
        clusterChart.getAxisLeft().resetAxisMinimum();
        clusterChart.getAxisLeft().resetAxisMaximum();
        clusterChart.setData(data);
        clusterChart.invalidate();
        setCardMetric("内容特征聚类", Math.min(4, videos.size()) + " 群体 · " + videos.size() + " 条");
    }

    /**
     * 深度结构区：星环、面积与流向图统一用筛选后的内容集构建。
     *
     * Sunburst 展开「账号 → 类型 → 年代」三层；中心摘要负责展示当前
     * 聚焦节点的名称与视频数，触控面按真实环带宽度计算。
     */
    private void renderDeepStructure(DataModels.Dataset dataset) {
        List<DataModels.Video> videos = dataset.data.videos;
        if (videos.isEmpty()) {
            sunburstChart.setRoot(null);
            treemapChart.setData(new ArrayList<>());
            flowChart.setData(new ArrayList<>(), new ArrayList<>());
            setCardMetric("账号 × 内容类型", "暂无");
            setCardMetric("类型主题面积", "暂无");
            setCardMetric("创作流向", "暂无");
            return;
        }

        TreeMap<String, Map<String, Integer>> hierarchy = new TreeMap<>();
        TreeMap<String, Integer> decadeTotals = new TreeMap<>();
        Map<String, Integer> typeTotals = new LinkedHashMap<>();
        for (DataModels.Video video : videos) {
            String account = accountLabel(cleanLabel(video.account, "未知账号"));
            String type = cleanLabel(video.type, "未标注");
            String decade = decadeLabel(parseDate(video));
            hierarchy.computeIfAbsent(account, key -> new TreeMap<>())
                    .merge(type, 1, Integer::sum);
            decadeTotals.merge(decade, 1, Integer::sum);
            typeTotals.merge(type, 1, Integer::sum);
        }

        // 第一圈是账号，第二圈是内容类型，第三圈是年代。
        SunburstChartView.Node root = new SunburstChartView.Node("全部内容", videos.size());
        for (Map.Entry<String, Map<String, Integer>> accountEntry
                : hierarchy.entrySet()) {
            int accountValue = 0;
            for (int value : accountEntry.getValue().values()) accountValue += value;
            SunburstChartView.Node accountNode =
                    new SunburstChartView.Node(accountEntry.getKey(), accountValue);
            TreeMap<String, TreeMap<String, Integer>> typeEras = new TreeMap<>();
            for (DataModels.Video video : videos) {
                if (!accountEntry.getKey().equals(
                        accountLabel(cleanLabel(video.account, "未知账号")))) continue;
                String type = cleanLabel(video.type, "未标注");
                String era = decadeLabel(parseDate(video));
                typeEras.computeIfAbsent(type, key -> new TreeMap<>()).merge(era, 1, Integer::sum);
            }
            for (Map.Entry<String, Integer> typeEntry
                    : accountEntry.getValue().entrySet()) {
                SunburstChartView.Node typeNode = new SunburstChartView.Node(
                        typeEntry.getKey(), typeEntry.getValue());
                TreeMap<String, Integer> eras = typeEras.get(typeEntry.getKey());
                if (eras != null) {
                    for (Map.Entry<String, Integer> era : eras.entrySet()) {
                        typeNode.children.add(new SunburstChartView.Node(
                                era.getKey(), era.getValue()));
                    }
                }
                accountNode.children.add(typeNode);
            }
            root.children.add(accountNode);
        }
        sunburstChart.setRoot(root);
        setCardMetric("账号 × 内容类型",
                hierarchy.size() + " 账号 · " + typeTotals.size() + " 类型");

        List<Map.Entry<String, Integer>> rankedTypes = rank(typeTotals);
        List<TreemapChartView.Item> treeItems = new ArrayList<>();
        // Keep the four leading themes and merge the tail into one readable
        // block. Five explicit blocks plus “其他” still leaves a tiny sliver
        // on 360dp-wide phones when the distribution is strongly skewed.
        int detailedTypes = Math.min(4, rankedTypes.size());
        int typeIndex = 0;
        for (int i = 0; i < detailedTypes; i++) {
            Map.Entry<String, Integer> entry = rankedTypes.get(i);
            treeItems.add(new TreemapChartView.Item(entry.getKey(), entry.getValue(),
                    ChartPalette.color(requireContext(), typeIndex++)));
        }
        if (detailedTypes < rankedTypes.size()) {
            int remainingTypes = rankedTypes.size() - detailedTypes;
            int remainingVideos = 0;
            for (int i = detailedTypes; i < rankedTypes.size(); i++) {
                remainingVideos += rankedTypes.get(i).getValue();
            }
            treeItems.add(new TreemapChartView.Item(
                    "其他 " + remainingTypes + " 类", remainingVideos,
                    ChartPalette.color(requireContext(), typeIndex)));
        }
        treemapChart.setData(treeItems);
        setCardMetric("类型主题面积", typeTotals.size() + " 类型");

        buildFlowChart(videos);
    }

    /**
     * 流向图保留体量最大的五类内容，其余类型合并为“其他 N 类”。
     * 中间列仍控制在六个节点以内，但总流量不会因为屏幕窄而丢失。
     * 年代使用五年区间，与星环图保持一致。
     */
    private void buildFlowChart(List<DataModels.Video> videos) {
        Map<String, Integer> typeCounts = new LinkedHashMap<>();
        for (DataModels.Video video : videos) {
            typeCounts.merge(cleanLabel(video.type, "未标注"), 1, Integer::sum);
        }
        List<Map.Entry<String, Integer>> topTypes = rank(typeCounts);
        int detailedTypes = Math.min(5, topTypes.size());
        Map<String, String> flowTypes = new LinkedHashMap<>();
        for (int i = 0; i < detailedTypes; i++) {
            flowTypes.put(topTypes.get(i).getKey(), topTypes.get(i).getKey());
        }
        if (detailedTypes < topTypes.size()) {
            String otherLabel = "其他 " + (topTypes.size() - detailedTypes) + " 类";
            for (int i = detailedTypes; i < topTypes.size(); i++) {
                flowTypes.put(topTypes.get(i).getKey(), otherLabel);
            }
        }

        Map<String, String> accountIds = new LinkedHashMap<>();
        Map<String, String> typeIds = new LinkedHashMap<>();
        Map<String, String> decadeIds = new LinkedHashMap<>();
        Map<String, FlowChartView.Node> nodes = new LinkedHashMap<>();
        Map<String, Float> accountToType = new LinkedHashMap<>();
        Map<String, Float> typeToDecade = new LinkedHashMap<>();
        for (DataModels.Video video : videos) {
            String account = accountLabel(cleanLabel(video.account, "未知账号"));
            String rawType = cleanLabel(video.type, "未标注");
            String type = flowTypes.getOrDefault(rawType, rawType);
            String decade = decadeLabel(parseDate(video));
            accountIds.computeIfAbsent(account, value -> "a" + accountIds.size());
            typeIds.computeIfAbsent(type, value -> "t" + typeIds.size());
            decadeIds.computeIfAbsent(decade, value -> "d" + decadeIds.size());
            accountToType.merge(accountIds.get(account) + "\u0000" + typeIds.get(type),
                    1f, Float::sum);
            typeToDecade.merge(typeIds.get(type) + "\u0000" + decadeIds.get(decade),
                    1f, Float::sum);
        }
        if (accountToType.isEmpty()) {
            flowChart.setData(new ArrayList<>(), new ArrayList<>());
            setCardMetric("创作流向", "暂无");
            return;
        }
        int colorIndex = 0;
        for (Map.Entry<String, String> entry : accountIds.entrySet()) {
            nodes.put(entry.getValue(), new FlowChartView.Node(entry.getValue(), entry.getKey(),
                    0, ChartPalette.color(requireContext(), colorIndex++)));
        }
        for (Map.Entry<String, String> entry : typeIds.entrySet()) {
            nodes.put(entry.getValue(), new FlowChartView.Node(entry.getValue(), entry.getKey(),
                    1, ChartPalette.color(requireContext(), colorIndex++)));
        }
        for (Map.Entry<String, String> entry : decadeIds.entrySet()) {
            nodes.put(entry.getValue(), new FlowChartView.Node(entry.getValue(), entry.getKey(),
                    2, ChartPalette.color(requireContext(), colorIndex++)));
        }
        List<FlowChartView.Link> links = new ArrayList<>();
        for (Map.Entry<String, Float> entry : accountToType.entrySet()) {
            String[] ids = entry.getKey().split("\u0000");
            links.add(new FlowChartView.Link(ids[0], ids[1], entry.getValue()));
        }
        for (Map.Entry<String, Float> entry : typeToDecade.entrySet()) {
            String[] ids = entry.getKey().split("\u0000");
            links.add(new FlowChartView.Link(ids[0], ids[1], entry.getValue()));
        }
        flowChart.setData(new ArrayList<>(nodes.values()), links);
        setCardMetric("创作流向", nodes.size() + " 节点 · " + links.size() + " 条路径");
    }

    private String cleanLabel(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }

    private String decadeLabel(LocalDate date) {
        if (date == null) return "日期未知";
        int start = date.getYear() / 5 * 5;
        return start + "–" + (start + 4);
    }

    /**
     * 微博动态：数据来自本地归档，按博主分组、组内按时间倒序。
     *
     * 两位博主的内容都在应用内渲染：列表给出摘要，点进去是
     * {@link WeiboDetailActivity}，正文、配图与评论区全部本地可看，
     * 不跳浏览器、也不跳微博客户端。微博即使过了"仅半年可见"期限，
     * 归档里的内容仍会保留。
     */
    private void renderWeibo(DataModels.Dataset dataset) {
        weiboList.removeAllViews();
        DataModels.RawData data = dataset.data;
        // 两位博主的内容放在一起展示：Warma 的归档里同时包含两位，
        // 怒九站点的归档只有怒九，这里做一次合并，保证任何站点都能看到两人。
        Map<String, DataModels.WeiboAccount> accounts = new java.util.LinkedHashMap<>();
        for (Site other : Site.values()) {
            DataModels.Dataset otherDataset = DataRepository.get().current(other);
            if (otherDataset == null || otherDataset.data == null || otherDataset.data.weibo == null) continue;
            for (Map.Entry<String, DataModels.WeiboAccount> entry : otherDataset.data.weibo.entrySet()) {
                DataModels.WeiboAccount existing = accounts.get(entry.getKey());
                DataModels.WeiboAccount candidate = entry.getValue();
                if (candidate == null || candidate.posts == null || candidate.posts.isEmpty()) continue;
                if (existing == null || existing.posts == null
                        || candidate.posts.size() > existing.posts.size()) {
                    accounts.put(entry.getKey(), candidate);
                }
            }
        }
        if (accounts == null || accounts.isEmpty()) {
            weiboSummary.setText("暂未收录微博动态");
            return;
        }
        // 当前站点对应的博主排在前面，另一位紧跟其后，两位都能看到。
        String ownKey = dataset.site == Site.WARMA ? "warma" : "nujiu";
        List<String> order = new ArrayList<>();
        order.add(ownKey);
        for (String key : accounts.keySet()) if (!key.equals(ownKey)) order.add(key);

        int totalPosts = 0;
        int totalComments = 0;
        int rendered = 0;
        for (String key : order) {
            DataModels.WeiboAccount account = accounts.get(key);
            if (account == null || account.posts == null || account.posts.isEmpty()) continue;
            List<DataModels.WeiboPost> posts = new ArrayList<>(account.posts);
            posts.sort((a, b) -> b.date.compareTo(a.date));
            totalPosts += posts.size();
            for (DataModels.WeiboPost post : posts) totalComments += post.commentTotal();

            weiboList.addView(weiboAccountHeader(account, key, posts.size()));

            for (DataModels.WeiboPost post : posts) {
                if (rendered++ >= 40) break;
                weiboList.addView(weiboPostCard(account, key, post, dataset.site));
            }
        }
        if (totalPosts == 0) {
            weiboSummary.setText("暂未收录该博主的微博动态");
            return;
        }
        weiboSummary.setText("两位博主本地归档 " + totalPosts + " 条微博 · " + totalComments
                + " 条评论（含回复）· 点开即可在应用内查看");
    }

    /** 博主信息头：头像 + 昵称 + 归档数量。 */
    private View weiboAccountHeader(DataModels.WeiboAccount account, String key, int postCount) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        int dp = (int) getResources().getDisplayMetrics().density;
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = weiboList.getChildCount() == 0 ? 0 : 18 * dp;
        row.setLayoutParams(params);

        com.google.android.material.imageview.ShapeableImageView avatar =
                new com.google.android.material.imageview.ShapeableImageView(requireContext());
        int size = 34 * dp;
        avatar.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        avatar.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
        WeiboImages.load(requireContext(), avatar, account.avatar, R.drawable.ic_avatar_placeholder);
        row.addView(avatar);

        LinearLayout texts = new LinearLayout(requireContext());
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, -2, 1f);
        textParams.setMarginStart(10 * dp);
        texts.setLayoutParams(textParams);
        TextView name = new TextView(requireContext());
        name.setText(account.name == null || account.name.isEmpty() ? key : account.name);
        name.setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleMedium);
        texts.addView(name);
        TextView count = new TextView(requireContext());
        count.setText("本地归档 " + postCount + " 条");
        count.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        count.setTextSize(11f);
        texts.addView(count);
        row.addView(texts);
        return row;
    }

    /** 单条微博卡片：正文采用微博信息流结构，带九宫格配图与互动栏。 */
    private View weiboPostCard(DataModels.WeiboAccount account, String key,
                               DataModels.WeiboPost post, Site site) {
        View card = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_weibo_post, weiboList, false);
        int dp = (int) getResources().getDisplayMetrics().density;
        ((TextView) card.findViewById(R.id.postAuthor))
                .setText(account.name == null || account.name.isEmpty() ? key : account.name);
        ((TextView) card.findViewById(R.id.postTime)).setText(post.date);
        WeiboImages.load(requireContext(), card.findViewById(R.id.postAvatar),
                account.avatar, R.drawable.ic_avatar_placeholder);

        TextView region = card.findViewById(R.id.postRegion);
        if (post.region == null || post.region.isEmpty()) {
            region.setVisibility(View.GONE);
        } else {
            region.setVisibility(View.VISIBLE);
            region.setText(post.region);
        }

        ((TextView) card.findViewById(R.id.postText)).setText(linkifyWeiboText(post.text));
        ((TextView) card.findViewById(R.id.postRepost)).setText(UiUtils.number(requireContext(), post.reposts));
        ((TextView) card.findViewById(R.id.postComment)).setText(String.valueOf(post.commentTotal()));
        ((TextView) card.findViewById(R.id.postLike)).setText(UiUtils.number(requireContext(), post.likes));

        LinearLayout pics = card.findViewById(R.id.postPics);
        List<String> images = post.pics == null ? new ArrayList<>() : post.pics;
        if (!images.isEmpty()) {
            pics.setVisibility(View.VISIBLE);
            addWeiboImageGrid(pics, images, dp);
        } else {
            pics.setVisibility(View.GONE);
        }

        card.setOnClickListener(v -> WeiboDetailActivity.open(this, site, post.id));
        return card;
    }

    /**
     * 配图网格：1 张大图，2–4 张两列，更多按三列铺开（模仿微博九宫格）。
     */
    private void addWeiboImageGrid(LinearLayout container, List<String> images, int dp) {
        int columns = images.size() == 1 ? 1 : images.size() <= 4 ? 2 : 3;
        int limit = Math.min(images.size(), 9);
        int gap = 4 * dp;
        for (int start = 0; start < limit; start += columns) {
            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, -2);
            if (start > 0) rowParams.topMargin = gap;
            row.setLayoutParams(rowParams);
            for (int column = 0; column < columns; column++) {
                int index = start + column;
                if (index >= limit) {
                    // 不足一行时用空白占位，保持图片尺寸一致。
                    View spacer = new View(requireContext());
                    LinearLayout.LayoutParams spacerParams = new LinearLayout.LayoutParams(0, 1, 1f);
                    if (column > 0) spacerParams.setMarginStart(gap);
                    spacer.setLayoutParams(spacerParams);
                    row.addView(spacer);
                    continue;
                }
                View tile = LayoutInflater.from(requireContext())
                        .inflate(R.layout.item_weibo_image, row, false);
                int height = columns == 1 ? 200 * dp : (columns == 2 ? 130 * dp : 100 * dp);
                LinearLayout.LayoutParams tileParams = new LinearLayout.LayoutParams(0, height, 1f);
                if (column > 0) tileParams.setMarginStart(gap);
                tile.setLayoutParams(tileParams);
                android.widget.ImageView image = tile.findViewById(R.id.weiboImage);
                image.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);
                WeiboImages.load(requireContext(), image, images.get(index), 0);
                final int position = index;
                tile.setOnClickListener(v -> WeiboImageActivity.open(
                        requireContext(), new ArrayList<>(images), position));
                row.addView(tile);
            }
            container.addView(row);
        }
    }

    /** 微博正文里的话题与 @ 用主题色高亮，阅读时更有层次。 */
    private CharSequence linkifyWeiboText(String text) {
        if (text == null) return "";
        android.text.SpannableString span = new android.text.SpannableString(text);
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("#[^#]{1,30}#|@[\\w\\u4e00-\\u9fa5-]{2,20}")
                .matcher(text);
        while (matcher.find()) {
            span.setSpan(new android.text.style.ForegroundColorSpan(
                            ContextCompat.getColor(requireContext(), R.color.primary)),
                    matcher.start(), matcher.end(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return span;
    }

    /** 类型 × 年代结构：把每个「类型 + 年代」组合的投稿量做成横向条形图。 */
    private void renderStructure(DataModels.Dataset dataset) {
        clearStructureSelections();
        Map<String, Integer> structure = new LinkedHashMap<>();
        for (DataModels.Video video : dataset.data.videos) {
            LocalDate date = parseDate(video);
            String type = video.type == null || video.type.isEmpty() ? "未标注" : video.type;
            String decade = date == null ? "未知" : (date.getYear() / 5 * 5) + "–" + (date.getYear() / 5 * 5 + 4);
            structure.merge(type + " · " + decade, 1, Integer::sum);
        }
        List<Map.Entry<String, Integer>> ranked = new ArrayList<>(structure.entrySet());
        ranked.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        setCardMetric("类型 × 年代结构", ranked.isEmpty() ? "暂无"
                : ranked.size() + " 组合");
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int shown = 0;
        for (Map.Entry<String, Integer> entry : ranked) {
            if (shown++ >= 8) break;
            entries.add(new BarEntry(labels.size(), entry.getValue()));
            // 横向条图的数值放在类别轴标签里：手机端没有悬停提示，柱端数值又会与顶部刻度撞车。
            // 同时把「2015–2019」压缩成「2015s」，缩短左轴留白、把宽度让给柱子。
            String text = entry.getKey().replaceAll("(\\d{4})–\\d{4}", "$1s");
            labels.add(text + "  " + entry.getValue());
        }
        if (entries.isEmpty()) {
            structureChart.clear();
            structureChart.setNoDataText("暂无结构数据");
            return;
        }
        BarDataSet set = new BarDataSet(entries, "投稿数量");
        ChartStyler.horizontalGradient(set, requireContext(), 1);
        set.setDrawValues(false);
        structureChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        structureChart.getXAxis().setLabelCount(Math.max(2, labels.size()), false);
        structureChart.getXAxis().setTextSize(9f);
        structureChart.getAxisLeft().setValueFormatter(numberFormatter());
        structureChart.setData(new BarData(set));
        structureChart.invalidate();
    }

    private void renderSimilar(DataModels.Dataset dataset) {
        List<DataModels.Video> videos = sortByDate(dataset.data.videos);
        List<String> titles = new ArrayList<>();
        int selectedPosition = 0;
        for (int i = 0; i < videos.size(); i++) {
            DataModels.Video video = videos.get(i);
            titles.add(video.title);
            if (video.bvid.equals(selectedSimilar)) selectedPosition = i;
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, titles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        similarSource.setAdapter(adapter);
        if (titles.isEmpty()) {
            similarList.removeAllViews();
            selectedSimilar = "";
            setCardMetric("相似内容检索", "暂无");
            return;
        }
        setCardMetric("相似内容检索", titles.size() + " 候选");
        similarSource.setSelection(selectedPosition, false);
        selectedSimilar = videos.get(selectedPosition).bvid;
        renderSimilarItems(dataset, videos.get(selectedPosition));
    }

    /** 网页端深度探索里由标题、字幕和互动直接支撑的两张补充图。 */
    private void renderDeepDetails(DataModels.Dataset dataset) {
        deepExtraCards.removeAllViews();

        // 投稿时间 × 字幕规模散点
        ScatterChart timeScatter = new ScatterChart(requireContext());
        ChartStyler.scatter(timeScatter, requireContext());
        List<ScatterDataSet> sets = new ArrayList<>();
        Map<String, List<Entry>> byType = new LinkedHashMap<>();
        Map<String, Integer> colorIndex = new LinkedHashMap<>();
        for (DataModels.Video video : dataset.data.videos) {
            LocalDate date = parseDate(video);
            if (date == null) continue;
            String type = cleanLabel(video.type, "未标注");
            float x = (float) date.toEpochDay();
            float y = video.sub_lines;
            Entry entry = new Entry(x, y, video.bvid);
            byType.computeIfAbsent(type, key -> new ArrayList<>()).add(entry);
            colorIndex.putIfAbsent(type, colorIndex.size());
        }
        for (Map.Entry<String, List<Entry>> entry : byType.entrySet()) {
            ScatterDataSet set = new ScatterDataSet(entry.getValue(), entry.getKey());
            set.setColor(ChartPalette.color(requireContext(), colorIndex.get(entry.getKey())));
            set.setScatterShape(ScatterChart.ScatterShape.CIRCLE);
            set.setScatterShapeSize(8f);
            sets.add(set);
        }
        ScatterData scatterData = new ScatterData();
        for (ScatterDataSet set : sets) scatterData.addDataSet(set);
        timeScatter.getXAxis().setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
            @Override public String getFormattedValue(float value) {
                try {
                    return LocalDate.ofEpochDay(Math.round(value)).toString().substring(0, 7);
                } catch (Exception e) {
                    return "";
                }
            }
        });
        timeScatter.getXAxis().setLabelCount(axisLabelCount(4), false);
        timeScatter.getLegend().setEnabled(false);
        timeScatter.setData(scatterData);
        addGeneratedCard(deepExtraCards, "投稿时间 × 字幕规模",
                byType.size() + " 类型 · " + dataset.data.videos.size() + " 条",
                "横轴为投稿时间、纵轴为字幕行；点按散点可打开对应视频。", timeScatter,
                dimenPx(240));
        timeScatter.setOnChartValueSelectedListener(new com.github.mikephil.charting.listener.OnChartValueSelectedListener() {
            @Override public void onValueSelected(Entry entry,
                                                  com.github.mikephil.charting.highlight.Highlight highlight) {
                if (entry.getData() instanceof String) {
                    VideoDetailActivity.open(RankingsFragment.this, (String) entry.getData());
                }
            }
            @Override public void onNothingSelected() {}
        });

        // 简介丰富度：字数区间对平均播放量的影响。
        String[] labels = {"无简介", "1–30字", "31–60字", "61–100字", "100字+"};
        int[] mins = {0, 1, 31, 61, 101};
        int[] maxs = {1, 31, 61, 101, Integer.MAX_VALUE};
        double[] views = new double[5];
        double[] rates = new double[5];
        int[] counts = new int[5];
        for (DataModels.Video video : dataset.data.videos) {
            int length = video.desc == null ? 0 : video.desc.trim().length();
            int bucket = 4;
            for (int i = 0; i < mins.length; i++) {
                if (length >= mins[i] && length < maxs[i]) {
                    bucket = i;
                    break;
                }
            }
            views[bucket] += video.view;
            rates[bucket] += video.view <= 0 ? 0 : video.like / video.view * 100;
            counts[bucket]++;
        }
        CombinedChart desc = new CombinedChart(requireContext());
        ChartStyler.combined(desc, requireContext());
        List<BarEntry> descBars = new ArrayList<>();
        List<Entry> descLines = new ArrayList<>();
        for (int i = 0; i < labels.length; i++) {
            descBars.add(new BarEntry(i, counts[i] == 0 ? 0 : (float) (views[i] / counts[i])));
            descLines.add(new Entry(i, counts[i] == 0 ? 0 : (float) (rates[i] / counts[i])));
        }
        BarDataSet descSet = new BarDataSet(descBars, "平均播放");
        ChartStyler.verticalGradient(descSet, requireContext(), 2);
        LineDataSet descLine = new LineDataSet(descLines, "平均点赞率");
        descLine.setColor(ChartPalette.color(requireContext(), 0));
        descLine.setLineWidth(2.5f);
        descLine.setDrawCircles(true);
        descLine.setCircleRadius(3f);
        descLine.setAxisDependency(com.github.mikephil.charting.components.YAxis.AxisDependency.RIGHT);
        CombinedData descData = new CombinedData();
        descData.setData(new BarData(descSet));
        descData.setData(new LineData(descLine));
        desc.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        desc.getXAxis().setLabelCount(labels.length, false);
        desc.getAxisRight().setEnabled(true);
        desc.getAxisRight().setDrawGridLines(false);
        desc.getAxisRight().setDrawAxisLine(false);
        desc.getAxisRight().setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
            @Override public String getFormattedValue(float value) {
                return String.format(java.util.Locale.CHINA, "%.1f%%", value);
            }
        });
        desc.getLegend().setEnabled(true);
        desc.setData(descData);
        addGeneratedCard(deepExtraCards, "简介丰富度分析",
                "简介字数 × 播放 / 点赞率",
                "简介越完整，内容是否获得更好的观看与互动表现。", desc,
                dimenPx(205));
    }

    /**
     * 网页端「深度洞察」中的两张评论图。
     * 评论包不进入主数据同步，只有进入本分区才按需加载。
     */
    private void renderCommentInsights(DataModels.Dataset dataset) {
        DataRepository repository = DataRepository.get();
        boolean hasComments = false;
        int totalComments = 0;
        TreeMap<Integer, Integer> byYear = new TreeMap<>();
        Map<String, double[]> commenters = new LinkedHashMap<>();
        for (DataModels.Video video : dataset.data.videos) {
            if (video.comments == null) continue;
            for (DataModels.VideoComment comment : video.comments) {
                if (comment == null) continue;
                hasComments = true;
                totalComments++;
                if (comment.ctime > 0) {
                    try {
                        int year = java.time.Instant.ofEpochSecond(comment.ctime)
                                .atZone(java.time.ZoneId.systemDefault()).getYear();
                        byYear.merge(year, 1, Integer::sum);
                    } catch (Exception ignored) {}
                }
                if (comment.name != null && !comment.name.trim().isEmpty()) {
                    double[] aggregate = commenters.computeIfAbsent(
                            comment.name.trim(), key -> new double[2]);
                    aggregate[0] += Math.max(0, comment.like);
                    aggregate[1] += 1;
                }
            }
        }

        if (!hasComments && !repository.isCommentsLoading(dataset.site)
                && repository.commentsError(dataset.site).isEmpty()) {
            repository.loadComments(requireContext(), dataset.site);
        }
        String waiting = repository.isCommentsLoading(dataset.site)
                ? "正在加载评论归档…" : repository.commentsError(dataset.site);
        if (waiting == null || waiting.trim().isEmpty()) {
            waiting = hasComments ? "当前筛选暂无评论" : "尚未加载评论归档";
        }

        BarChart yearChart = new BarChart(requireContext());
        ChartStyler.bar(yearChart, requireContext());
        List<BarEntry> yearEntries = new ArrayList<>();
        List<String> yearLabels = new ArrayList<>();
        int index = 0;
        Map.Entry<Integer, Integer> peakYear = null;
        for (Map.Entry<Integer, Integer> entry : byYear.entrySet()) {
            yearEntries.add(new BarEntry(index++, entry.getValue()));
            yearLabels.add(String.valueOf(entry.getKey()));
            if (peakYear == null || entry.getValue() > peakYear.getValue()) peakYear = entry;
        }
        if (yearEntries.isEmpty()) {
            yearChart.clear();
            yearChart.setNoDataText(waiting);
        } else {
            BarDataSet set = new BarDataSet(yearEntries, "评论数");
            ChartStyler.verticalGradient(set, requireContext(), 3);
            set.setDrawValues(false);
            yearChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(yearLabels));
            yearChart.getXAxis().setLabelCount(axisLabelCount(Math.min(7, yearLabels.size())), false);
            yearChart.setData(new BarData(set));
            yearChart.invalidate();
        }
        addGeneratedCard(deepExtraCards, "评论年度趋势",
                peakYear == null ? waiting : peakYear.getKey() + " · " + peakYear.getValue() + " 条",
                "抓取到的评论按发表年份分布；数据来自网页端按需加载的评论归档。",
                yearChart, dimenPx(205));

        List<Map.Entry<String, double[]>> ranked = new ArrayList<>(commenters.entrySet());
        ranked.sort((a, b) -> Double.compare(b.getValue()[0], a.getValue()[0]));
        if (ranked.size() > 15) ranked = ranked.subList(0, 15);
        com.github.mikephil.charting.charts.HorizontalBarChart rank =
                new com.github.mikephil.charting.charts.HorizontalBarChart(requireContext());
        ChartStyler.horizontalBar(rank, requireContext());
        List<BarEntry> rankEntries = new ArrayList<>();
        List<String> rankLabels = new ArrayList<>();
        for (int i = ranked.size() - 1; i >= 0; i--) {
            Map.Entry<String, double[]> entry = ranked.get(i);
            String[] detail = {entry.getKey(), String.valueOf((int) entry.getValue()[1])};
            rankEntries.add(new BarEntry(rankLabels.size(),
                    (float) entry.getValue()[0], detail));
            rankLabels.add(shortText(entry.getKey(), 10) + "  "
                    + UiUtils.number(requireContext(), entry.getValue()[0]));
        }
        if (rankEntries.isEmpty()) {
            rank.clear();
            rank.setNoDataText(waiting);
        } else {
            BarDataSet set = new BarDataSet(rankEntries, "评论获赞");
            ChartStyler.horizontalGradient(set, requireContext(), 2);
            set.setDrawValues(false);
            rank.getXAxis().setValueFormatter(new IndexAxisValueFormatter(rankLabels));
            rank.getXAxis().setTextSize(9f);
            rank.getXAxis().setLabelCount(Math.max(2, rankLabels.size()), false);
            rank.getAxisLeft().setValueFormatter(numberFormatter());
            rank.setData(new BarData(set));
            rank.setOnChartValueSelectedListener(
                    new com.github.mikephil.charting.listener.OnChartValueSelectedListener() {
                        @Override public void onValueSelected(Entry entry,
                                com.github.mikephil.charting.highlight.Highlight highlight) {
                            if (entry.getData() instanceof String[]) {
                                String[] detail = (String[]) entry.getData();
                                setGeneratedMetric(rank, detail[0] + " · 获赞 "
                                        + UiUtils.number(requireContext(), entry.getY())
                                        + " · " + detail[1] + " 条评论");
                            }
                        }
                        @Override public void onNothingSelected() {}
                    });
            rank.invalidate();
        }
        addGeneratedCard(deepExtraCards, "评论活跃用户 TOP 15",
                ranked.isEmpty() ? waiting : ranked.get(0).getKey() + " · "
                        + UiUtils.number(requireContext(), ranked.get(0).getValue()[0]),
                "按抓取到的评论总赞数排序；点按横条可查看完整昵称与评论数。",
                rank, dimenPx(430));
    }

    private void renderSimilarItems(DataModels.Dataset dataset, DataModels.Video source) {
        similarList.removeAllViews();
        List<DataModels.Video> scored = new ArrayList<>();
        List<Double> scores = new ArrayList<>();
        for (DataModels.Video video : dataset.data.videos) {
            if (video.bvid.equals(source.bvid)) continue;
            scored.add(video);
            scores.add(similarity(source, video));
        }
        sortScores(scored, scores);
        for (int i = 0; i < Math.min(8, scored.size()); i++) {
            DataModels.Video video = scored.get(i);
            View card = LayoutInflater.from(requireContext()).inflate(R.layout.item_insight, similarList, false);
            TextView title = card.findViewById(R.id.title);
            TextView body = card.findViewById(R.id.body);
            title.setText(video.title);
            body.setText(String.format(java.util.Locale.CHINA, "相似度 %.0f%% · %s · %s · %s 播放",
                    scores.get(i) * 100,
                    video.type == null || video.type.isEmpty() ? "未标注" : video.type,
                    video.account_short,
                    UiUtils.number(requireContext(), video.view)));
            card.setOnClickListener(v -> VideoDetailActivity.open(this, video.bvid));
            similarList.addView(card);
        }
    }

    private void sortScores(List<DataModels.Video> videos, List<Double> scores) {
        for (int i = 0; i < videos.size(); i++) {
            for (int j = i + 1; j < videos.size(); j++) {
                if (scores.get(j) > scores.get(i)) {
                    DataModels.Video tempVideo = videos.set(i, videos.get(j));
                    videos.set(j, tempVideo);
                    Double tempScore = scores.set(i, scores.get(j));
                    scores.set(j, tempScore);
                }
            }
        }
    }

    private double similarity(DataModels.Video a, DataModels.Video b) {
        Set<String> at = new HashSet<>();
        Set<String> bt = new HashSet<>();
        for (DataModels.Tag tag : a.tags) at.add(tag.name);
        for (DataModels.Tag tag : b.tags) bt.add(tag.name);
        Set<String> intersection = new HashSet<>(at);
        intersection.retainAll(bt);
        Set<String> union = new HashSet<>(at);
        union.addAll(bt);
        double tagScore = union.isEmpty() ? 0 : intersection.size() * 1.0 / union.size();
        double typeScore = a.type != null && a.type.equals(b.type) ? 1 : 0;
        double accountScore = a.account != null && a.account.equals(b.account) ? 1 : 0;
        double durationScore = Math.exp(-Math.abs(Math.log(1 + a.duration_seconds)
                - Math.log(1 + b.duration_seconds)));
        LocalDate ad = parseDate(a);
        LocalDate bd = parseDate(b);
        double dateScore = ad == null || bd == null ? 0
                : Math.exp(-Math.abs(ChronoUnit.DAYS.between(ad, bd)) / 365D);
        return tagScore * .45 + typeScore * .20 + accountScore * .10
                + durationScore * .15 + dateScore * .10;
    }

    private double[][] standardize(double[][] raw) {
        int n = raw.length;
        int dim = n == 0 ? 0 : raw[0].length;
        double[][] result = new double[n][dim];
        for (int d = 0; d < dim; d++) {
            double mean = 0;
            for (double[] row : raw) mean += row[d];
            mean /= Math.max(1, n);
            double variance = 0;
            for (double[] row : raw) variance += Math.pow(row[d] - mean, 2);
            double sd = Math.sqrt(variance / Math.max(1, n));
            if (sd < 1e-9) sd = 1;
            for (int i = 0; i < n; i++) result[i][d] = (raw[i][d] - mean) / sd;
        }
        return result;
    }

    private int[] kmeans(double[][] features, int k, int iterations) {
        Random random = new Random(42);
        int n = features.length;
        int dim = n == 0 ? 0 : features[0].length;
        int[] assignment = new int[n];
        double[][] centers = new double[k][dim];
        for (int c = 0; c < k; c++) {
            centers[c] = features[random.nextInt(Math.max(1, n))].clone();
        }
        for (int iter = 0; iter < iterations; iter++) {
            boolean changed = false;
            for (int i = 0; i < n; i++) {
                int best = 0;
                double bestDistance = Double.MAX_VALUE;
                for (int c = 0; c < k; c++) {
                    double distance = 0;
                    for (int d = 0; d < dim; d++) {
                        distance += Math.pow(features[i][d] - centers[c][d], 2);
                    }
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        best = c;
                    }
                }
                if (assignment[i] != best) changed = true;
                assignment[i] = best;
            }
            for (int c = 0; c < k; c++) {
                double[] next = new double[dim];
                int count = 0;
                for (int i = 0; i < n; i++) {
                    if (assignment[i] == c) {
                        count++;
                        for (int d = 0; d < dim; d++) next[d] += features[i][d];
                    }
                }
                if (count == 0) {
                    centers[c] = features[random.nextInt(n)].clone();
                } else {
                    for (int d = 0; d < dim; d++) centers[c][d] = next[d] / count;
                }
            }
            if (!changed) break;
        }
        return assignment;
    }

    private Map<String, Integer> tags(DataModels.Dataset dataset) {
        Map<String, Integer> tags = new LinkedHashMap<>();
        for (DataModels.Video video : dataset.data.videos) {
            for (DataModels.Tag tag : video.tags) {
                tags.put(tag.name, tags.getOrDefault(tag.name, 0) + 1);
            }
        }
        return tags;
    }

    private int count(Map<String, Integer> map, String key) {
        return map.getOrDefault(key, 0);
    }

    private List<Map.Entry<String, Integer>> rank(Map<String, Integer> map) {
        List<Map.Entry<String, Integer>> list = new ArrayList<>(map.entrySet());
        list.sort((a, b) -> b.getValue().compareTo(a.getValue()));
        return list;
    }

    private List<DataModels.Video> sortByDate(List<DataModels.Video> source) {
        List<DataModels.Video> list = new ArrayList<>(source);
        list.sort((a, b) -> (b.pubdate_iso == null ? b.date : b.pubdate_iso)
                .compareTo(a.pubdate_iso == null ? a.date : a.pubdate_iso));
        return list;
    }

    private List<DataModels.Video> sortByDateAscending(List<DataModels.Video> source) {
        List<DataModels.Video> list = new ArrayList<>(source);
        list.sort((a, b) -> (a.pubdate_iso == null ? a.date : a.pubdate_iso)
                .compareTo(b.pubdate_iso == null ? b.date : b.pubdate_iso));
        return list;
    }

    private LocalDate parseDate(DataModels.Video video) {
        String text = video.pubdate_iso == null || video.pubdate_iso.length() < 10
                ? video.date : video.pubdate_iso;
        if (text == null || text.length() < 10) return null;
        try {
            return LocalDate.parse(text.substring(0, 10), DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (Exception e) {
            return null;
        }
    }

    private void addInsight(LinearLayout container, String title, String body) {
        View card = LayoutInflater.from(requireContext()).inflate(R.layout.item_insight, container, false);
        TextView titleText = card.findViewById(R.id.title);
        TextView bodyText = card.findViewById(R.id.body);
        titleText.setText(title);
        bodyText.setText(body);
        container.addView(card);
    }

    private String maxEntry(Map<String, Integer> map) {
        Map.Entry<String, Integer> max = null;
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            if (max == null || entry.getValue() > max.getValue()) max = entry;
        }
        return max == null ? "暂无" : max.getKey() + " · " + max.getValue() + " 次";
    }

    private String mapToText(Map<String, Integer> map) {
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            if (builder.length() > 0) builder.append("，");
            builder.append(entry.getKey()).append(" ").append(entry.getValue());
        }
        return builder.length() == 0 ? "暂无" : builder.toString();
    }

    private int maxNumericKey(Map<Integer, Integer> map) {
        int key = -1;
        int value = -1;
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            if (entry.getValue() > value) {
                key = entry.getKey();
                value = entry.getValue();
            }
        }
        return key;
    }

    private int maxIndex(int[] values) {
        int index = -1;
        int best = -1;
        for (int i = 0; i < values.length; i++) {
            if (values[i] > best) {
                best = values[i];
                index = i;
            }
        }
        return index;
    }

    private String weekdayName(int day) {
        switch (day) {
            case 1: return "周一";
            case 2: return "周二";
            case 3: return "周三";
            case 4: return "周四";
            case 5: return "周五";
            case 6: return "周六";
            case 7: return "周日";
            default: return "暂无";
        }
    }
}


