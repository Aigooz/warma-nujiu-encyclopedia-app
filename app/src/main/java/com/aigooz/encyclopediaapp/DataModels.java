package com.aigooz.encyclopediaapp;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DataModels {
    private DataModels() {}

    public static class RawData {
        public String docx_version = "";
        public TableSync table_sync = new TableSync();
        public long total_sub_lines;
        public long total_view;
        public long total_like;
        public long total_danmaku;
        public long total_coin;
        public long total_reply;
        public long total_favorite;
        public long total_share;
        public double total_duration;
        public Map<String, Long> yearly_danmaku = new LinkedHashMap<>();
        public List<Meme> top_memes = new ArrayList<>();
        public String insights_generated_at = "";
        public Map<String, Follower> followers = new LinkedHashMap<>();
        public Map<String, Profile> profiles = new LinkedHashMap<>();
        public Map<String, WeiboAccount> weibo = new LinkedHashMap<>();
        public List<Video> videos = new ArrayList<>();
    }

    /**
     * 网页端「表格联动」的直接数据源。
     *
     * 手机端只展示全站快照与两个账号的时间范围/间隔，不复制桌面端整张表；
     * 字段仍按 data.js 原样反序列化，便于后续筛选范围一致。
     */
    public static class TableSync {
        public List<String> sources = new ArrayList<>();
        public String generated_at = "";
        public int record_count;
        public double field_completeness;
        public int max_gap_days;
        public double avg_gap_days;
        public List<TableAccount> accounts = new ArrayList<>();
    }

    public static class TableAccount {
        public String account = "";
        public int record_count;
        public String first_date = "";
        public String last_date = "";
        public int max_gap_days;
        public double avg_gap_days;
    }

    /** 微博账号快照：只保留展示需要的字段，避免把整段 HTML 塞进内存。 */
    public static class WeiboAccount {
        public String uid = "";
        public String name = "";
        public String avatar = "";
        public String fetched_at = "";
        public boolean complete;
        public int count;
        public List<WeiboPost> posts = new ArrayList<>();
    }

    public static class WeiboPost {
        public String id = "";
        public String date = "";
        public String text = "";
        public double reposts;
        public double comments;
        public double likes;
        public String region = "";
        public String url = "";
        public List<String> pics = new ArrayList<>();
        /** 评论区：顶层评论 + 每条评论下的楼中楼，全部来自本地归档。 */
        public List<WeiboComment> comments_data = new ArrayList<>();

        public int commentTotal() {
            int total = 0;
            for (WeiboComment comment : comments_data) {
                total += 1 + (comment.replies == null ? 0 : comment.replies.size());
            }
            return total;
        }

        /** 微博正文里可能带 [表情] 标记，列表里截断显示。 */
        public String preview(int limit) {
            if (text == null) return "";
            String flat = text.replace('\n', ' ').trim();
            return flat.length() <= limit ? flat : flat.substring(0, limit) + "…";
        }
    }

    public static class WeiboComment {
        public String user = "";
        public String avatar = "";
        public String date = "";
        public String text = "";
        public double likes;
        public String region = "";
        public boolean is_author;
        public List<WeiboReply> replies = new ArrayList<>();
    }

    public static class WeiboReply {
        public String user = "";
        public String date = "";
        public String text = "";
        public double likes;
        public boolean is_author;
    }

    public static class Profile {
        public String mid = "";
        public String name = "";
        public String sign = "";
        public long fans;
        public String face = "";
        public String avatar = "";
        public int level;
    }

    public static class Follower {
        public String name = "";
        public long follower;
    }

    public static class CoveragePage {
        public int page;
        public String cid = "";
        public String title = "";
        public String subtitle = "";
        public int subtitle_lines;
        public int historical_danmaku;
        public String danmaku = "";
        public int current_danmaku;
        public int available_danmaku;
    }

    public static class Coverage {
        public String checked_at = "";
        public List<CoveragePage> pages = new ArrayList<>();
        public String metadata = "";
    }

    public static class Video {
        public long no;
        public String title = "";
        public String date = "";
        public String pubdate_iso = "";
        public String type = "";
        public String account = "";
        public String account_short = "";
        public long sub_lines;
        public long subtitle_available_lines;
        public long sub_chars;
        public String bvid = "";
        public String aid = "";
        public String duration = "";
        public double duration_seconds;
        public String pic = "";
        public String desc = "";
        public String summary = "";
        public List<Tag> tags = new ArrayList<>();
        public List<List<Double>> dm_profile = new ArrayList<>();
        public List<Peak> peaks = new ArrayList<>();
        public List<Meme> memes = new ArrayList<>();
        public List<Honor> honors = new ArrayList<>();
        /** 网页端按需加载的评论归档；主 data.js 不包含这部分。 */
        public List<VideoComment> comments = new ArrayList<>();
        public double view;
        public double danmaku;
        public double reply;
        public double favorite;
        public double coin;
        public double share;
        public double like;
        public double gap_days;
        public String gap_band = "";
        public String table_source = "";
        public int intro_count;
        public Coverage coverage = new Coverage();

        public double metric(String key) {
            switch (key) {
                case "like": return like;
                case "danmaku": return danmaku;
                case "coin": return coin;
                case "favorite": return favorite;
                case "reply": return reply;
                case "share": return share;
                case "sub_lines": return sub_lines;
                default: return view;
            }
        }

        public double interactionRate() {
            return view <= 0 ? 0 : (like + coin + favorite + share + reply + danmaku) * 100.0 / view;
        }
    }

    public static class Tag {
        public long id;
        public String name = "";
    }

    public static class Peak {
        public double t;
        public double count;
        public List<String> samples = new ArrayList<>();
    }

    public static class Meme {
        public String content = "";
        public double count;
    }

    public static class VideoComment {
        public long rpid;
        public String name = "";
        public double like;
        public long ctime;
        public String message = "";
    }

    public static class Honor {
        public int type;
        public String desc = "";
    }

    public static class Quiz {
        public long id;
        public String category = "";
        public String difficulty = "normal";
        public String format = "mc";
        public int points = 1;
        public String q = "";
        public List<String> options = new ArrayList<>();
        public int answer;
        public String explanation = "";
    }

    public static class Dataset {
        public final Site site;
        public final RawData data;
        public final List<Quiz> quiz;
        public final boolean fromCache;

        public Dataset(Site site, RawData data, List<Quiz> quiz, boolean fromCache) {
            this.site = site;
            this.data = data;
            this.quiz = quiz;
            this.fromCache = fromCache;
        }
    }
}
