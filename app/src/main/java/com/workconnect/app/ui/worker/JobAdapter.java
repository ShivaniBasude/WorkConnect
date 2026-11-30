package com.workconnect.app.ui.worker;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.workconnect.app.R;
import com.workconnect.app.model.Job;
import com.workconnect.app.model.JobStatus;

import java.util.ArrayList;
import java.util.List;

public class JobAdapter extends RecyclerView.Adapter<JobAdapter.JobViewHolder> {

    public interface OnJobClickListener {
        void onJobClick(Job job);
    }

    private final List<Job> jobList = new ArrayList<>();
    private final OnJobClickListener listener;

    public JobAdapter(OnJobClickListener listener) {
        this.listener = listener;
    }

    public void setJobs(List<Job> jobs) {
        this.jobList.clear();
        if (jobs != null) {
            this.jobList.addAll(jobs);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_job_card, parent, false);
        return new JobViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {
        Job job = jobList.get(position);
        holder.bind(job, listener);
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }

    static class JobViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvSkill;
        private final TextView tvAiMatch;
        private final TextView tvStatus;
        private final TextView tvTitle;
        private final TextView tvEmployerName;
        private final TextView tvEmployerRating;
        private final TextView tvBudget;
        private final TextView tvDistance;
        private final TextView tvSchedule;

        public JobViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSkill = itemView.findViewById(R.id.tv_job_skill);
            tvAiMatch = itemView.findViewById(R.id.tv_job_ai_match);
            tvStatus = itemView.findViewById(R.id.tv_job_status);
            tvTitle = itemView.findViewById(R.id.tv_job_title);
            tvEmployerName = itemView.findViewById(R.id.tv_employer_name);
            tvEmployerRating = itemView.findViewById(R.id.tv_employer_rating);
            tvBudget = itemView.findViewById(R.id.tv_job_budget);
            tvDistance = itemView.findViewById(R.id.tv_job_distance);
            tvSchedule = itemView.findViewById(R.id.tv_job_schedule);
        }

        public void bind(Job job, OnJobClickListener listener) {
            Context context = itemView.getContext();
            tvSkill.setText(job.getSkill());

            if (tvAiMatch != null) {
                int score = job.getAiMatchScore();
                if (score > 0) {
                    tvAiMatch.setVisibility(View.VISIBLE);
                    tvAiMatch.setText("✦ " + score + "% AI Match");
                } else {
                    tvAiMatch.setVisibility(View.GONE);
                }
            }

            tvTitle.setText(job.getTitle());
            tvEmployerName.setText("Posted by " + job.getEmployerName());
            tvEmployerRating.setText(String.format(java.util.Locale.getDefault(), "%.1f", job.getEmployerRating()));
            tvBudget.setText(String.format(java.util.Locale.getDefault(), "₹%.0f", job.getBudget()));
            tvDistance.setText(String.format(java.util.Locale.getDefault(), "%.1f km", job.getDistanceKm()));
            tvSchedule.setText(job.getScheduledDateTime());

            // Color-code Status Badge with clean icons
            JobStatus status = job.getStatus() != null ? job.getStatus() : JobStatus.OPEN;

            int textColor;
            int bgColor;
            String statusLabel;
            switch (status) {
                case ASSIGNED:
                    statusLabel = "● ASSIGNED";
                    textColor = ContextCompat.getColor(context, R.color.status_assigned);
                    bgColor = ContextCompat.getColor(context, R.color.status_assigned_bg);
                    break;
                case IN_PROGRESS:
                    statusLabel = "⏳ IN PROGRESS";
                    textColor = ContextCompat.getColor(context, R.color.status_in_progress);
                    bgColor = ContextCompat.getColor(context, R.color.status_in_progress_bg);
                    break;
                case COMPLETED:
                    statusLabel = "✓ COMPLETED";
                    textColor = ContextCompat.getColor(context, R.color.status_completed);
                    bgColor = ContextCompat.getColor(context, R.color.status_completed_bg);
                    break;
                case CANCELLED:
                    statusLabel = "✕ CANCELLED";
                    textColor = ContextCompat.getColor(context, R.color.status_cancelled);
                    bgColor = ContextCompat.getColor(context, R.color.status_cancelled_bg);
                    break;
                case OPEN:
                default:
                    statusLabel = "● OPEN";
                    textColor = ContextCompat.getColor(context, R.color.status_open);
                    bgColor = ContextCompat.getColor(context, R.color.status_open_bg);
                    break;
            }

            tvStatus.setText(statusLabel);
            tvStatus.setTextColor(textColor);
            tvStatus.setBackgroundTintList(ColorStateList.valueOf(bgColor));

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onJobClick(job);
                }
            });
        }
    }
}
