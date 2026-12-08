package com.unsia.pawmood.ui;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.unsia.pawmood.R;
import com.unsia.pawmood.model.CatSignal;

import java.util.List;

/**
 * Sesi 5 (4.5 RecyclerView + 4.1 Clickable Image + 4.3 Popup Menu)
 * Dilengkapi animasi ringan pop-in dan bounce saat mengetuk favorit.
 */
public class SignalAdapter extends RecyclerView.Adapter<SignalAdapter.SignalViewHolder> {

    private static final String TAG = SignalAdapter.class.getSimpleName();

    public interface OnSignalListener {
        void onSignalClick(CatSignal signal);
        void onToggleFavorite(CatSignal signal);
        void onShareSignal(CatSignal signal);
    }

    private final Context context;
    private List<CatSignal> items;
    private final OnSignalListener listener;
    private int lastAnimatedPos = -1;

    public SignalAdapter(Context context, List<CatSignal> items, OnSignalListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    public void updateData(List<CatSignal> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SignalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cat_signal, parent, false);
        return new SignalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SignalViewHolder holder, int position) {
        CatSignal current = items.get(position);
        holder.tvEmoji.setText(current.getEmojiBadge());
        holder.tvTitle.setText(current.getTitle());
        holder.tvMeaning.setText(current.getShortMeaning());
        holder.tvMood.setText(current.getMoodLevel());

        if ("Senang".equalsIgnoreCase(current.getMoodLevel())) {
            holder.tvMood.setBackgroundResource(R.drawable.bg_mood_happy);
        } else if ("Penasaran".equalsIgnoreCase(current.getMoodLevel())) {
            holder.tvMood.setBackgroundResource(R.drawable.bg_mood_curious);
        } else {
            holder.tvMood.setBackgroundResource(R.drawable.bg_mood_alert);
        }

        holder.ivFavorite.setImageResource(current.isFavorite()
                ? R.drawable.ic_heart_filled
                : R.drawable.ic_heart_outline);

        // Animasi pop-in ringan saat kartu muncul
        if (position > lastAnimatedPos) {
            Animation anim = AnimationUtils.loadAnimation(context, R.anim.card_pop_in);
            holder.itemView.startAnimation(anim);
            lastAnimatedPos = position;
        }

        // Clickable ImageView dengan animasi bounce lucu
        holder.ivFavorite.setOnClickListener(v -> {
            v.animate().scaleX(1.3f).scaleY(1.3f).setDuration(110)
                    .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(110).start())
                    .start();
            Log.d(TAG, "Favorit diklik untuk: " + current.getTitle());
            listener.onToggleFavorite(current);
        });

        holder.itemView.setOnClickListener(v -> {
            Animation tap = AnimationUtils.loadAnimation(context, R.anim.bounce_tap);
            v.startAnimation(tap);
            listener.onSignalClick(current);
        });

        holder.btnMore.setOnClickListener(v -> showPopup(v, current));
    }

    private void showPopup(View anchor, CatSignal signal) {
        PopupMenu popup = new PopupMenu(context, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_signal_popup, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_signal_detail) {
                listener.onSignalClick(signal);
                return true;
            } else if (id == R.id.popup_signal_fav) {
                listener.onToggleFavorite(signal);
                return true;
            } else if (id == R.id.popup_signal_share) {
                listener.onShareSignal(signal);
                return true;
            }
            return false;
        });
        popup.show();
    }

    @Override
    public int getItemCount() {
        return items == null ? 0 : items.size();
    }

    static class SignalViewHolder extends RecyclerView.ViewHolder {
        final TextView tvEmoji, tvTitle, tvMeaning, tvMood;
        final ImageView ivFavorite;
        final ImageButton btnMore;

        SignalViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmoji = itemView.findViewById(R.id.tv_signal_emoji);
            tvTitle = itemView.findViewById(R.id.tv_signal_title);
            tvMeaning = itemView.findViewById(R.id.tv_signal_meaning);
            tvMood = itemView.findViewById(R.id.tv_signal_mood);
            ivFavorite = itemView.findViewById(R.id.iv_signal_fav);
            btnMore = itemView.findViewById(R.id.btn_signal_more);
        }
    }
}
