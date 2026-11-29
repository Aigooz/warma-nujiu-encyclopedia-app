package com.aigooz.encyclopediaapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** 手机端封面画廊：固定 16:9 卡片，常驻标题层，点按进入视频详情。 */
final class CoverGalleryAdapter
        extends RecyclerView.Adapter<CoverGalleryAdapter.Holder> {

    private final Consumer<DataModels.Video> onOpen;
    private List<DataModels.Video> videos = new ArrayList<>();

    CoverGalleryAdapter(Consumer<DataModels.Video> onOpen) {
        this.onOpen = onOpen;
    }

    void submit(List<DataModels.Video> next) {
        List<DataModels.Video> updated = next == null ? new ArrayList<>() : new ArrayList<>(next);
        androidx.recyclerview.widget.DiffUtil.DiffResult diff =
                androidx.recyclerview.widget.DiffUtil.calculateDiff(
                        new androidx.recyclerview.widget.DiffUtil.Callback() {
                            @Override public int getOldListSize() {
                                return videos.size();
                            }

                            @Override public int getNewListSize() {
                                return updated.size();
                            }

                            @Override public boolean areItemsTheSame(int oldPos, int newPos) {
                                return videos.get(oldPos).bvid.equals(updated.get(newPos).bvid);
                            }

                            @Override public boolean areContentsTheSame(int oldPos, int newPos) {
                                return videos.get(oldPos) == updated.get(newPos);
                            }
                        });
        videos = updated;
        diff.dispatchUpdatesTo(this);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cover_gallery, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        DataModels.Video video = videos.get(position);
        holder.title.setText(video.title == null ? "" : video.title);
        holder.meta.setText(video.date + " · " + accountLabel(video.account) + " · "
                + UiUtils.number(holder.itemView.getContext(), video.view) + " 播放");
        holder.duration.setText(UiUtils.duration(video));
        holder.duration.setVisibility(
                holder.duration.getText().length() == 0 ? View.GONE : View.VISIBLE);
        holder.honor.setVisibility(video.honors != null && !video.honors.isEmpty()
                ? View.VISIBLE : View.GONE);
        holder.itemView.setContentDescription((video.title == null ? "" : video.title)
                + "，" + video.date + "，"
                + UiUtils.number(holder.itemView.getContext(), video.view) + " 播放");
        holder.itemView.setOnClickListener(v -> onOpen.accept(video));

        String cover = video.pic == null ? "" : video.pic.replace("http://", "https://");
        Glide.with(holder.cover)
                .load(cover)
                .centerCrop()
                .placeholder(R.drawable.ic_video)
                .error(R.drawable.ic_video)
                .transition(DrawableTransitionOptions.withCrossFade(180))
                .into(holder.cover);
    }

    @Override
    public void onViewRecycled(@NonNull Holder holder) {
        Glide.with(holder.cover).clear(holder.cover);
        super.onViewRecycled(holder);
    }

    @Override
    public int getItemCount() {
        return videos.size();
    }

    private String accountLabel(String account) {
        if (account == null || account.isEmpty()) return "未知账号";
        return account.contains("小号") ? "小号" : "主号";
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ShapeableImageView cover;
        final TextView title;
        final TextView meta;
        final TextView duration;
        final TextView honor;

        Holder(View itemView) {
            super(itemView);
            cover = itemView.findViewById(R.id.galleryCover);
            title = itemView.findViewById(R.id.galleryTitle);
            meta = itemView.findViewById(R.id.galleryMeta);
            duration = itemView.findViewById(R.id.galleryDuration);
            honor = itemView.findViewById(R.id.galleryHonor);
        }
    }
}
