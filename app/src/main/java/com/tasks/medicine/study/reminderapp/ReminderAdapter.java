package com.tasks.medicine.study.reminderapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class ReminderAdapter extends RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder> {

    private final Context context;
    private final List<Reminder> reminderList;
    private List<Integer> selectedPositions = new ArrayList<>();

    public ReminderAdapter(Context context, List<Reminder> reminderList) {
        this.context = context;
        this.reminderList = reminderList;
    }

    @Override
    public ReminderViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.reminder_list_row, parent, false);
        return new ReminderViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ReminderViewHolder holder, int position) {
        Reminder r = reminderList.get(position);

        holder.rTitleTextView.setText(r.getReminderTitle());
        holder.rTOFTextView.setText(r.getReminderTOF());
        holder.rDOFTextView.setText(r.getReminderDOF());

        // Show SMS badge only when both phone and message are present
        holder.smsBadge.setVisibility(r.hasSms() ? View.VISIBLE : View.GONE);

        // Highlight selected card
        if (selectedPositions.contains(position)) {
            holder.cardView.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.colorPrimaryLight));
        } else {
            holder.cardView.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.bgCard));
        }
    }

    @Override
    public int getItemCount() {
        return reminderList.size();
    }

    public void setSelectedPositions(int previousPosition, List<Integer> selectedPositions) {
        this.selectedPositions = selectedPositions;
        if (previousPosition != -1) notifyItemChanged(previousPosition);
        if (!this.selectedPositions.isEmpty()) notifyItemChanged(this.selectedPositions.get(0));
    }

    public Reminder getItem(int position) {
        return reminderList.get(position);
    }

    // ── ViewHolder ────────────────────────────────────────────────────────────

    protected static class ReminderViewHolder extends RecyclerView.ViewHolder {
        protected final TextView rTitleTextView;
        protected final TextView rTOFTextView;
        protected final TextView rDOFTextView;
        protected final TextView smsBadge;
        protected final MaterialCardView cardView; // safe: layout root IS MaterialCardView

        public ReminderViewHolder(View view) {
            super(view);
            // The root of reminder_list_row.xml is MaterialCardView
            cardView       = (MaterialCardView) view;
            rTitleTextView = view.findViewById(R.id.reminder_title_tvw);
            rTOFTextView   = view.findViewById(R.id.reminder_tof_tvw);
            rDOFTextView   = view.findViewById(R.id.reminder_dof_tvw);
            smsBadge       = view.findViewById(R.id.reminder_sms_badge);
        }
    }
}
