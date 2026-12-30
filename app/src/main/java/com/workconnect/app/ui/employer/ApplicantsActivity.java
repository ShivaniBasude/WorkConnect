package com.workconnect.app.ui.employer;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.workconnect.app.R;
import com.workconnect.app.model.Applicant;
import com.workconnect.app.model.Job;
import com.workconnect.app.model.JobStatus;
import com.workconnect.app.ui.common.RatingActivity;
import com.workconnect.app.viewmodel.JobViewModel;

import java.util.Locale;

public class ApplicantsActivity extends AppCompatActivity {

    public static final String EXTRA_JOB_ID = "extra_job_id";

    private MaterialToolbar toolbar;
    private TextView tvJobSkill, tvJobStatus, tvJobTitle, tvBudgetInfo;
    private View layoutEmployerOtps;
    private TextView tvEmployerStartOtp, tvEmployerExtraCost;
    private MaterialButton btnEmployerCompleteJob, btnEmployerRegenerateOtp;
    private RecyclerView rvApplicants;
    private ProgressBar progressBar;
    private View layoutEmpty;

    private ApplicantAdapter adapter;
    private JobViewModel jobViewModel;
    private String jobId;
    private Job currentJob;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_applicants);

        jobId = getIntent().getStringExtra(EXTRA_JOB_ID);
        if (jobId == null) {
            Toast.makeText(this, "Job not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupRecyclerView();
        setupViewModel();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar_applicants);
        tvJobSkill = findViewById(R.id.tv_applicants_job_skill);
        tvJobStatus = findViewById(R.id.tv_applicants_job_status);
        tvJobTitle = findViewById(R.id.tv_applicants_job_title);
        tvBudgetInfo = findViewById(R.id.tv_applicants_budget_info);
        layoutEmployerOtps = findViewById(R.id.layout_employer_otps);
        tvEmployerStartOtp = findViewById(R.id.tv_employer_start_otp);
        tvEmployerExtraCost = findViewById(R.id.tv_employer_extra_cost);
        btnEmployerRegenerateOtp = findViewById(R.id.btn_employer_regenerate_otp);
        btnEmployerCompleteJob = findViewById(R.id.btn_employer_complete_job);
        rvApplicants = findViewById(R.id.rv_applicants);
        progressBar = findViewById(R.id.pb_applicants);
        layoutEmpty = findViewById(R.id.layout_applicants_empty);

        toolbar.setNavigationOnClickListener(v -> finish());

        if (btnEmployerRegenerateOtp != null) {
            btnEmployerRegenerateOtp.setOnClickListener(v -> {
                if (currentJob == null) return;
                currentJob.regenerateOtps();
                com.workconnect.app.data.MockData.persistJob(currentJob);
                bindJobHeader(currentJob);
                Toast.makeText(this, "New verification OTP generated: " + currentJob.getStartOtp(), Toast.LENGTH_SHORT).show();
            });
        }

        btnEmployerCompleteJob.setOnClickListener(v -> {
            if (currentJob == null) return;
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Verify Work & Release Payment")
                    .setMessage(String.format(Locale.getDefault(),
                            "Are you satisfied with the work completed for '%s'?\n\nConfirming will verify the job, release payment of ₹%.0f to the worker, and mark the job as Completed.",
                            currentJob.getTitle(), currentJob.getTotalAmount()))
                    .setPositiveButton("Approve & Release Payment", (dialog, which) -> {
                        jobViewModel.verifyAndCompleteJob(currentJob.getId(), null, currentJob.getMaterialCost());
                        Toast.makeText(this, "Work approved & payment released to worker!", Toast.LENGTH_LONG).show();
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void setupRecyclerView() {
        adapter = new ApplicantAdapter(this::showHireConfirmationDialog);
        rvApplicants.setLayoutManager(new LinearLayoutManager(this));
        rvApplicants.setAdapter(adapter);
    }

    private void setupViewModel() {
        jobViewModel = new ViewModelProvider(this).get(JobViewModel.class);

        jobViewModel.getIsLoading().observe(this, loading -> {
            progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        });

        jobViewModel.getCurrentJob().observe(this, job -> {
            if (job != null) {
                currentJob = job;
                bindJobHeader(job);
            }
        });

        jobViewModel.getApplicants().observe(this, applicants -> {
            adapter.setApplicants(applicants);
            boolean empty = applicants == null || applicants.isEmpty();
            layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            rvApplicants.setVisibility(empty ? View.GONE : View.VISIBLE);
        });

        jobViewModel.getActionMessage().observe(this, message -> {
            if (message != null && !message.isEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
            }
        });

        jobViewModel.loadJobDetails(jobId);
        jobViewModel.loadApplicants(jobId);
    }

    private void bindJobHeader(Job job) {
        tvJobSkill.setText(job.getSkill());
        tvJobTitle.setText(job.getTitle());
        tvBudgetInfo.setText(String.format(Locale.getDefault(), "Budget: ₹%.0f • %s",
                job.getBudget(), job.getScheduledDateTime()));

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

        tvJobStatus.setText(statusLabel);
        tvJobStatus.setTextColor(textColor);
        tvJobStatus.setBackgroundTintList(ColorStateList.valueOf(bgColor));

        if (status == JobStatus.ASSIGNED || status == JobStatus.IN_PROGRESS) {
            layoutEmployerOtps.setVisibility(View.VISIBLE);
            tvEmployerStartOtp.setText(String.format("🔑 Start Work OTP: %s (Share with worker upon arrival)", job.getStartOtp()));
            if (tvEmployerExtraCost != null) {
                if (job.getMaterialCost() > 0) {
                    tvEmployerExtraCost.setVisibility(View.VISIBLE);
                    tvEmployerExtraCost.setText(String.format(Locale.getDefault(),
                            "💰 Additional Material Cost Requested: ₹%.0f (Total Payout: ₹%.0f)",
                            job.getMaterialCost(), job.getTotalAmount()));
                } else {
                    tvEmployerExtraCost.setVisibility(View.GONE);
                }
            }
        } else {
            layoutEmployerOtps.setVisibility(View.GONE);
        }
    }

    private void showHireConfirmationDialog(Applicant applicant) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Confirm Hiring")
                .setMessage(String.format(Locale.getDefault(),
                        "Are you sure you want to hire %s for ₹%.0f/hr?\n\nThe job status will change to ASSIGNED.",
                        applicant.getWorkerName(), applicant.getHourlyRate()))
                .setPositiveButton("Confirm & Hire", (dialog, which) -> {
                    jobViewModel.hireApplicant(jobId, applicant.getId());
                    showPostHireOptions(applicant);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showPostHireOptions(Applicant applicant) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Worker Assigned!")
                .setMessage(String.format("%s has been assigned to this gig. Once the work is done, you can submit feedback.", applicant.getWorkerName()))
                .setPositiveButton("Rate Worker", (dialog, which) -> {
                    Intent intent = new Intent(this, RatingActivity.class);
                    intent.putExtra(RatingActivity.EXTRA_TARGET_NAME, applicant.getWorkerName());
                    intent.putExtra(RatingActivity.EXTRA_IS_RATING_WORKER, true);
                    startActivity(intent);
                })
                .setNegativeButton("Done", null)
                .show();
    }
}
