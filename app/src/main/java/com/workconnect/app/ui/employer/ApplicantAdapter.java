package com.workconnect.app.ui.employer;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.workconnect.app.R;
import com.workconnect.app.model.Applicant;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ApplicantAdapter extends RecyclerView.Adapter<ApplicantAdapter.ApplicantViewHolder> {

    public interface OnHireClickListener {
        void onHireClick(Applicant applicant);
    }

    private final List<Applicant> applicants = new ArrayList<>();
    private final OnHireClickListener listener;

    public ApplicantAdapter(OnHireClickListener listener) {
        this.listener = listener;
    }

    public void setApplicants(List<Applicant> list) {
        this.applicants.clear();
        if (list != null) {
            this.applicants.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ApplicantViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_applicant_card, parent, false);
        return new ApplicantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ApplicantViewHolder holder, int position) {
        Applicant applicant = applicants.get(position);
        holder.bind(applicant, listener);
    }

    @Override
    public int getItemCount() {
        return applicants.size();
    }

    static class ApplicantViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvName;
        private final TextView tvAiBadge;
        private final TextView tvRating;
        private final TextView tvAppliedTime;
        private final TextView tvDistance;
        private final TextView tvRate;
        private final ChipGroup chipGroupSkills;
        private final MaterialButton btnHire;

        public ApplicantViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_applicant_name);
            tvAiBadge = itemView.findViewById(R.id.tv_applicant_ai_badge);
            tvRating = itemView.findViewById(R.id.tv_applicant_rating);
            tvAppliedTime = itemView.findViewById(R.id.tv_applicant_applied_time);
            tvDistance = itemView.findViewById(R.id.tv_applicant_distance);
            tvRate = itemView.findViewById(R.id.tv_applicant_rate);
            chipGroupSkills = itemView.findViewById(R.id.chip_group_applicant_skills);
            btnHire = itemView.findViewById(R.id.btn_hire_applicant);
        }

        public void bind(Applicant applicant, OnHireClickListener listener) {
            Context context = itemView.getContext();
            tvName.setText(applicant.getWorkerName());
            if (tvAiBadge != null) {
                tvAiBadge.setText("✦ " + applicant.getAiMatchScore() + "% AI Match");
            }
            tvRating.setText(String.format(Locale.getDefault(), "%.1f", applicant.getRating()));
            tvAppliedTime.setText(String.format("• Applied %s", applicant.getAppliedDate()));
            tvDistance.setText(String.format(Locale.getDefault(), "%.1f km away", applicant.getDistanceKm()));
            tvRate.setText(String.format(Locale.getDefault(), "₹%.0f/hr", applicant.getHourlyRate()));

            // Populate Skill chips
            chipGroupSkills.removeAllViews();
            if (applicant.getSkills() != null) {
                for (String skill : applicant.getSkills()) {
                    Chip chip = new Chip(context);
                    chip.setText(skill);
                    chip.setTextSize(11);
                    chip.setChipMinHeight(28);
                    chip.setClickable(false);
                    chip.setCheckable(false);
                    chip.setChipBackgroundColor(ColorStateList.valueOf(ContextCompat.getColor(context, R.color.surface_variant)));
                    chip.setTextColor(ContextCompat.getColor(context, R.color.text_primary));
                    chipGroupSkills.addView(chip);
                }
            }

            if (applicant.isHired()) {
                btnHire.setText("Hired");
                btnHire.setEnabled(false);
                btnHire.setBackgroundColor(ContextCompat.getColor(context, R.color.status_completed));
                btnHire.setIconResource(R.drawable.ic_check_circle);
            } else {
                btnHire.setText("Hire");
                btnHire.setEnabled(true);
                btnHire.setIcon(null);
                btnHire.setBackgroundColor(ContextCompat.getColor(context, R.color.primary));
                btnHire.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onHireClick(applicant);
                    }
                });
            }
        }
    }
}
