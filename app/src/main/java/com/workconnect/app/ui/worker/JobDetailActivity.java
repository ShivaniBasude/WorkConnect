package com.workconnect.app.ui.worker;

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
import com.workconnect.app.R;
import com.workconnect.app.model.Job;
import com.workconnect.app.model.JobStatus;
import com.workconnect.app.viewmodel.JobViewModel;

import java.util.Locale;

public class JobDetailActivity extends AppCompatActivity {

    public static final String EXTRA_JOB_ID = "extra_job_id";

    private MaterialToolbar toolbar;
    private TextView tvSkill, tvStatus, tvTitle, tvBudget, tvDistance, tvSchedule;
    private TextView tvDescription, tvEmployerName, tvEmployerRating, tvAddress, tvBottomPayout;
    private MaterialButton btnApply;
    private ProgressBar pbApply;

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

        jobViewModel.loadJobDetails(jobId);
    }

    private void bindJobDetails(Job job) {
        tvSkill.setText(job.getSkill());
        tvTitle.setText(job.getTitle());
        tvBudget.setText(String.format(Locale.getDefault(), "₹%.0f", job.getBudget()));
        tvBottomPayout.setText(String.format(Locale.getDefault(), "₹%.0f", job.getBudget()));
        tvDistance.setText(String.format(Locale.getDefault(), "%.1f km", job.getDistanceKm()));
        tvSchedule.setText(job.getScheduledDateTime());
        tvDescription.setText(job.getDescription());
        tvEmployerName.setText(job.getEmployerName());
        tvEmployerRating.setText(String.format(Locale.getDefault(), "%.1f ★ Employer Rating", job.getEmployerRating()));
        tvAddress.setText(job.getAddress());

        // Status badge
        JobStatus status = job.getStatus() != null ? job.getStatus() : JobStatus.OPEN;
        tvStatus.setText(status.name());

        int textColor = ContextCompat.getColor(this, R.color.status_open);
        int bgColor = ContextCompat.getColor(this, R.color.status_open_bg);
        if (status == JobStatus.ASSIGNED) {
            textColor = ContextCompat.getColor(this, R.color.status_assigned);
            bgColor = ContextCompat.getColor(this, R.color.status_assigned_bg);
        } else if (status == JobStatus.IN_PROGRESS) {
            textColor = ContextCompat.getColor(this, R.color.status_in_progress);
            bgColor = ContextCompat.getColor(this, R.color.status_in_progress_bg);
        } else if (status == JobStatus.COMPLETED) {
            textColor = ContextCompat.getColor(this, R.color.status_completed);
            bgColor = ContextCompat.getColor(this, R.color.status_completed_bg);
        }

        tvStatus.setTextColor(textColor);
        tvStatus.setBackgroundTintList(ColorStateList.valueOf(bgColor));

        // Check if already applied
        if (job.isAppliedByMe()) {
            setAppliedState();
        }
    }

    private void handleApply() {
        btnApply.setEnabled(false);
        pbApply.setVisibility(View.VISIBLE);

        // Simulate network call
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
