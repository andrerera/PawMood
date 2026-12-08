package com.unsia.pawmood.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.unsia.pawmood.R;
import com.unsia.pawmood.model.CareLog;

import java.util.List;

/**
 * Adapter RecyclerView untuk Tab 4: Log Perawatan & Jadwal Vaksin Anabul.
 */
public class CareLogAdapter extends RecyclerView.Adapter<CareLogAdapter.CareViewHolder> {

    public interface OnCareLogListener {
        void onShareLog(CareLog log);
        void onDialVet(CareLog log);
        void onDeleteLog(CareLog log);
    }

    private final Context context;
    private List<CareLog> logs;
    private final OnCareLogListener listener;

    public CareLogAdapter(Context context, List<CareLog> logs, OnCareLogListener listener) {
        this.context = context;
        this.logs = logs;
        this.listener = listener;
    }

    public void updateData(List<CareLog> newLogs) {
        this.logs = newLogs;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CareViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_care_log, parent, false);
        return new CareViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CareViewHolder holder, int position) {
        CareLog log = logs.get(position);
        holder.tvCatName.setText("🐱 " + log.getCatName() + " — " + log.getCareType());
        holder.tvSchedule.setText(log.getFormattedSchedule()
                + (log.isReminderEnabled() ? "  •  Pengingat Aktif" : ""));
        holder.tvSigns.setText("Mood: " + log.getMoodObserved() + " | Sinyal: " + log.getSignsSummary());
        holder.tvNotes.setText(log.getNotes());

        holder.btnMore.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, v);
            popup.getMenuInflater().inflate(R.menu.menu_care_popup, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.popup_care_dial) {
                    listener.onDialVet(log);
                    return true;
                } else if (id == R.id.popup_care_share) {
                    listener.onShareLog(log);
                    return true;
                } else if (id == R.id.popup_care_delete) {
                    listener.onDeleteLog(log);
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return logs == null ? 0 : logs.size();
    }

    static class CareViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCatName, tvSchedule, tvSigns, tvNotes;
        final ImageButton btnMore;

        CareViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCatName = itemView.findViewById(R.id.tv_care_cat_name);
            tvSchedule = itemView.findViewById(R.id.tv_care_schedule);
            tvSigns = itemView.findViewById(R.id.tv_care_signs);
            tvNotes = itemView.findViewById(R.id.tv_care_notes);
            btnMore = itemView.findViewById(R.id.btn_care_more);
        }
    }
}
