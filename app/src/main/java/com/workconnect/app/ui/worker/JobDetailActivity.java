package com.workconnect.app.ui.worker;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.workconnect.app.R;
import com.workconnect.app.model.Job;
import com.workconnect.app.model.JobStatus;
import com.workconnect.app.ui.common.RatingActivity;
import com.workconnect.app.viewmodel.JobViewModel;

import java.util.Locale;

public class JobDetailActivity extends AppCompatActivity {

    public static final String EXTRA_JOB_ID = "extra_job_id";

    private MaterialToolbar toolbar;
    private TextView tvSkill, tvStatus, tvTitle, tvBudget, tvDistance, tvSchedule;
    private TextView tvDescription, tvEmployerName, tvEmployerRating, tvAddress, tvBottomPayout;
    private MaterialButton btnApply;
    private ProgressBar pbApply;

    // AI Views
    private TextView tvDetailAiChip, tvDetailAiReason;
    private MaterialCardView cardAiInsight;

    // Milestone Celebration Views
    private MaterialCardView cardCelebration;
    private android.widget.ImageView ivCelebrationIcon;
    private TextView tvCelebrationTitle, tvCelebrationSubtitle;

    // Lifecycle & Verification Views
    private View layoutLifecycleStart, layoutLifecycleInProgress, layoutLifecycleCompleted;
    private TextInputEditText etStartOtp, etMaterialCost;
    private MaterialButton btnVerifyStartOtp, btnSubmitWorkApproval;
    private MaterialButton btnToggleBeforePhoto, btnToggleAfterPhoto, btnWorkerRateEmployer;
    private TextView tvCompletedPayoutDetails;

    private JobViewModel jobViewModel;
    private String jobId;
    private Job currentJob;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_job_detail);

        jobId = getIntent().getStringExtra(EXTRA_JOB_ID);
        if (jobId == null) {
            Toast.makeText(this, "Job not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupViewModel();
        setupLifecycleListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar_job_detail);
        tvSkill = findViewById(R.id.tv_detail_skill);
        tvStatus = findViewById(R.id.tv_detail_status);
        tvTitle = findViewById(R.id.tv_detail_title);
        tvBudget = findViewById(R.id.tv_detail_budget);
        tvDistance = findViewById(R.id.tv_detail_distance);
        tvSchedule = findViewById(R.id.tv_detail_schedule);
        tvDescription = findViewById(R.id.tv_detail_description);
        tvEmployerName = findViewById(R.id.tv_detail_employer_name);
        tvEmployerRating = findViewById(R.id.tv_detail_employer_rating);
        tvAddress = findViewById(R.id.tv_detail_address);
        tvBottomPayout = findViewById(R.id.tv_bottom_payout);
        btnApply = findViewById(R.id.btn_apply_job);
        pbApply = findViewById(R.id.pb_apply);

        // AI Views
        tvDetailAiChip = findViewById(R.id.tv_detail_ai_chip);
        cardAiInsight = findViewById(R.id.card_ai_insight);
        tvDetailAiReason = findViewById(R.id.tv_detail_ai_reason);

        // Milestone Celebration Views
        cardCelebration = findViewById(R.id.card_milestone_celebration);
        ivCelebrationIcon = findViewById(R.id.iv_celebration_icon);
        tvCelebrationTitle = findViewById(R.id.tv_celebration_title);
        tvCelebrationSubtitle = findViewById(R.id.tv_celebration_subtitle);

        // Lifecycle Views
        layoutLifecycleStart = findViewById(R.id.layout_lifecycle_start);
        layoutLifecycleInProgress = findViewById(R.id.layout_lifecycle_in_progress);
        layoutLifecycleCompleted = findViewById(R.id.layout_lifecycle_completed);
        etStartOtp = findViewById(R.id.et_start_otp);
        etMaterialCost = findViewById(R.id.et_material_cost);
        btnVerifyStartOtp = findViewById(R.id.btn_verify_start_otp);
        btnSubmitWorkApproval = findViewById(R.id.btn_submit_work_approval);
        btnToggleBeforePhoto = findViewById(R.id.btn_toggle_before_photo);
        btnToggleAfterPhoto = findViewById(R.id.btn_toggle_after_photo);
        btnWorkerRateEmployer = findViewById(R.id.btn_worker_rate_employer);
        tvCompletedPayoutDetails = findViewById(R.id.tv_completed_payout_details);

        toolbar.setNavigationOnClickListener(v -> finish());
        btnApply.setOnClickListener(v -> handleApply());
    }

    private void setupViewModel() {
        jobViewModel = new ViewModelProvider(this).get(JobViewModel.class);

        jobViewModel.getCurrentJob().observe(this, job -> {
            if (job != null) {
                currentJob = job;
                bindJobDetails(job);
            }
        });

        jobViewModel.getActionMessage().observe(this, message -> {
            if (message != null && !message.isEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });

        jobViewModel.loadJobDetails(jobId);
    }

    private void bindJobDetails(Job job) {
        tvSkill.setText(job.getSkill());
        tvTitle.setText(job.getTitle());
        tvBudget.setText(String.format(Locale.getDefault(), "₹%.0f", job.getBudget()));
        tvDistance.setText(String.format(Locale.getDefault(), "%.1f km", job.getDistanceKm()));
        tvSchedule.setText(job.getScheduledDateTime());
        tvDescription.setText(job.getDescription());
        tvEmployerName.setText(job.getEmployerName());
        tvEmployerRating.setText(String.format(Locale.getDefault(), "%.1f ★ Employer Rating", job.getEmployerRating()));
        tvAddress.setText(job.getAddress());

        // Update Bottom Bar Payout
        double totalPayout = job.getTotalAmount();
        tvBottomPayout.setText(String.format(Locale.getDefault(), "₹%.0f", totalPayout));

        // AI Smart Match Insight
        if (job.getAiMatchScore() > 0) {
            tvDetailAiChip.setVisibility(View.VISIBLE);
            tvDetailAiChip.setText(String.format(Locale.getDefault(), "✦ %d%% AI Match", job.getAiMatchScore()));
            cardAiInsight.setVisibility(View.VISIBLE);
            tvDetailAiReason.setText(job.getAiMatchReason());
        } else {
            tvDetailAiChip.setVisibility(View.GONE);
            cardAiInsight.setVisibility(View.GONE);
        }

        // Status badge
        JobStatus status = job.getStatus() != null ? job.getStatus() : JobStatus.OPEN;
        String statusLabel = "● OPEN";
        int textColor = ContextCompat.getColor(this, R.color.status_open);
        int bgColor = ContextCompat.getColor(this, R.color.status_open_bg);
        if (status == JobStatus.ASSIGNED) {
            statusLabel = "● ASSIGNED";
            textColor = ContextCompat.getColor(this, R.color.status_assigned);
            bgColor = ContextCompat.getColor(this, R.color.status_assigned_bg);
        } else if (status == JobStatus.IN_PROGRESS) {
            statusLabel = "⏳ IN PROGRESS";
            textColor = ContextCompat.getColor(this, R.color.status_in_progress);
            bgColor = ContextCompat.getColor(this, R.color.status_in_progress_bg);
        } else if (status == JobStatus.COMPLETED) {
            statusLabel = "✓ COMPLETED";
            textColor = ContextCompat.getColor(this, R.color.status_completed);
            bgColor = ContextCompat.getColor(this, R.color.status_completed_bg);
        }

        tvStatus.setText(statusLabel);
        tvStatus.setTextColor(textColor);
        tvStatus.setBackgroundTintList(ColorStateList.valueOf(bgColor));

        // Lifecycle Panels Visibility & Celebration Milestones
        if (status == JobStatus.ASSIGNED) {
            layoutLifecycleStart.setVisibility(View.VISIBLE);
            layoutLifecycleInProgress.setVisibility(View.GONE);
            layoutLifecycleCompleted.setVisibility(View.GONE);
            if (cardCelebration != null) cardCelebration.setVisibility(View.GONE);
            findViewById(R.id.layout_bottom_apply).setVisibility(View.GONE);
        } else if (status == JobStatus.IN_PROGRESS) {
            layoutLifecycleStart.setVisibility(View.GONE);
            layoutLifecycleInProgress.setVisibility(View.VISIBLE);
            layoutLifecycleCompleted.setVisibility(View.GONE);
            findViewById(R.id.layout_bottom_apply).setVisibility(View.GONE);

            // Trigger Milestone Celebration for Start
            if (cardCelebration != null) {
                cardCelebration.setVisibility(View.VISIBLE);
                cardCelebration.setCardBackgroundColor(ContextCompat.getColor(this, R.color.status_in_progress_bg));
                cardCelebration.setStrokeColor(ContextCompat.getColor(this, R.color.status_in_progress));
                ivCelebrationIcon.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_check_circle));
                ivCelebrationIcon.setColorFilter(ContextCompat.getColor(this, R.color.status_in_progress));
                tvCelebrationTitle.setText("🎉 Arrival Verified & Work Started!");
                tvCelebrationTitle.setTextColor(ContextCompat.getColor(this, R.color.status_in_progress));
                tvCelebrationSubtitle.setText("Start OTP confirmed. You can now capture proof photos & log materials.");
                animateCelebrationCard();
            }

            // Update photo buttons
            btnToggleBeforePhoto.setText(job.isBeforePhotoUploaded() ? "✓ Before Photo (Uploaded)" : "📷 Before Photo (Tap to Add)");
            btnToggleAfterPhoto.setText(job.isAfterPhotoUploaded() ? "✓ After Photo (Uploaded)" : "📷 After Repair (Tap to Add)");
        } else if (status == JobStatus.COMPLETED) {
            layoutLifecycleStart.setVisibility(View.GONE);
            layoutLifecycleInProgress.setVisibility(View.GONE);
            layoutLifecycleCompleted.setVisibility(View.VISIBLE);
            findViewById(R.id.layout_bottom_apply).setVisibility(View.GONE);

            // Trigger Milestone Celebration for Completion
            if (cardCelebration != null) {
                cardCelebration.setVisibility(View.VISIBLE);
                cardCelebration.setCardBackgroundColor(ContextCompat.getColor(this, R.color.status_completed_bg));
                cardCelebration.setStrokeColor(ContextCompat.getColor(this, R.color.status_completed));
                ivCelebrationIcon.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_check_circle));
                ivCelebrationIcon.setColorFilter(ContextCompat.getColor(this, R.color.status_completed));
                tvCelebrationTitle.setText("🏆 Gig Successfully Completed!");
                tvCelebrationTitle.setTextColor(ContextCompat.getColor(this, R.color.status_completed));
                tvCelebrationSubtitle.setText("Proof of work & completion verified. Total payment released to your UPI wallet.");
                animateCelebrationCard();
            }

            tvCompletedPayoutDetails.setText(String.format(Locale.getDefault(),
                    "✓ Job Verified & Completed! Total Payment of ₹%.0f (Base: ₹%.0f + Materials: ₹%.0f) has been released to your UPI wallet.",
                    job.getTotalAmount(), job.getBudget(), job.getMaterialCost()));
        } else {
            layoutLifecycleStart.setVisibility(View.GONE);
            layoutLifecycleInProgress.setVisibility(View.GONE);
            layoutLifecycleCompleted.setVisibility(View.GONE);
            if (cardCelebration != null) cardCelebration.setVisibility(View.GONE);
            findViewById(R.id.layout_bottom_apply).setVisibility(View.VISIBLE);

            if (job.isAppliedByMe()) {
                setAppliedState();
            }
        }
    }

    private void animateCelebrationCard() {
        if (cardCelebration == null) return;
        cardCelebration.setScaleX(0.85f);
        cardCelebration.setScaleY(0.85f);
        cardCelebration.setAlpha(0f);
        cardCelebration.animate()
                .scaleX(1.0f)
                .scaleY(1.0f)
                .alpha(1.0f)
                .setInterpolator(new android.view.animation.OvershootInterpolator(1.4f))
                .setDuration(450)
                .start();
    }

    private void setupLifecycleListeners() {
        // Step 1: Verify Start OTP
        btnVerifyStartOtp.setOnClickListener(v -> {
            String otp = etStartOtp.getText() != null ? etStartOtp.getText().toString().trim() : "";
            if (otp.length() != 4) {
                Toast.makeText(this, "Please enter a valid 4-digit OTP", Toast.LENGTH_SHORT).show();
                return;
            }
            jobViewModel.verifyAndStartJob(jobId, otp);
        });

        // Step 2: Proof Photos
        btnToggleBeforePhoto.setOnClickListener(v -> {
            jobViewModel.toggleProofPhoto(jobId, true);
            Toast.makeText(this, "Proof photo captured & attached to work log", Toast.LENGTH_SHORT).show();
        });

        btnToggleAfterPhoto.setOnClickListener(v -> {
            jobViewModel.toggleProofPhoto(jobId, false);
            Toast.makeText(this, "After-repair proof photo captured & attached", Toast.LENGTH_SHORT).show();
        });

        // Step 3: Submit Work for Employer Approval
        if (btnSubmitWorkApproval != null) {
            btnSubmitWorkApproval.setOnClickListener(v -> {
                String matCostStr = etMaterialCost.getText() != null ? etMaterialCost.getText().toString().trim() : "0";
                double matCost = 0.0;
                try {
                    matCost = Double.parseDouble(matCostStr);
                } catch (NumberFormatException ignored) {}

                jobViewModel.submitProofAndCost(jobId, matCost);
                new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                        .setTitle("Work Proof Submitted! 📋")
                        .setMessage("Your before/after proof photos and material costs have been submitted. The employer will inspect the completed work on site and release payment.")
                        .setPositiveButton("OK", null)
                        .show();
            });
        }

        // Step 4: Rate Employer
        btnWorkerRateEmployer.setOnClickListener(v -> {
            if (currentJob != null) {
                Intent intent = new Intent(this, RatingActivity.class);
                intent.putExtra(RatingActivity.EXTRA_TARGET_NAME, currentJob.getEmployerName());
                intent.putExtra(RatingActivity.EXTRA_IS_RATING_WORKER, false);
                startActivity(intent);
            }
        });
    }

    private void handleApply() {
        btnApply.setEnabled(false);
        pbApply.setVisibility(View.VISIBLE);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            pbApply.setVisibility(View.GONE);
            jobViewModel.applyToJob(jobId);
            setAppliedState();
            Toast.makeText(JobDetailActivity.this, R.string.applied_success, Toast.LENGTH_SHORT).show();
        }, 700);
    }

    private void setAppliedState() {
        btnApply.setText(R.string.applied_success);
        btnApply.setIconResource(R.drawable.ic_check_circle);
        btnApply.setEnabled(false);
        btnApply.setBackgroundColor(ContextCompat.getColor(this, R.color.status_completed));
    }
}
