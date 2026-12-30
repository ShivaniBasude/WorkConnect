package com.workconnect.app.ui.employer;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.workconnect.app.R;
import com.workconnect.app.data.SessionManager;
import com.workconnect.app.model.Job;
import com.workconnect.app.model.JobStatus;
import com.workconnect.app.ui.worker.JobAdapter;
import com.workconnect.app.viewmodel.JobViewModel;

import java.util.ArrayList;
import java.util.List;

public class EmployerJobsFragment extends Fragment {

    private JobViewModel jobViewModel;
    private JobAdapter jobAdapter;
    private RecyclerView rvJobs;
    private View layoutEmpty;
    private TextView tvActiveCount, tvTotalCount;
    private SwipeRefreshLayout swipeRefresh;
    private MaterialButton btnEmptyPost;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_employer_jobs, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvJobs = view.findViewById(R.id.rv_employer_jobs);
        layoutEmpty = view.findViewById(R.id.layout_employer_empty);
        tvActiveCount = view.findViewById(R.id.tv_stat_active_count);
        tvTotalCount = view.findViewById(R.id.tv_stat_total_count);
        swipeRefresh = view.findViewById(R.id.swipe_refresh_employer_jobs);
        btnEmptyPost = view.findViewById(R.id.btn_employer_empty_post);

        jobAdapter = new JobAdapter(job -> {
            Intent intent = new Intent(requireContext(), ApplicantsActivity.class);
            intent.putExtra(ApplicantsActivity.EXTRA_JOB_ID, job.getId());
            startActivity(intent);
        });

        rvJobs.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvJobs.setAdapter(jobAdapter);

        if (btnEmptyPost != null) {
            btnEmptyPost.setOnClickListener(v -> {
                if (getActivity() != null) {
                    BottomNavigationView bnv = getActivity().findViewById(R.id.employer_bottom_nav);
                    if (bnv != null) {
                        bnv.setSelectedItemId(R.id.nav_employer_post_job);
                    }
                }
            });
        }

        if (swipeRefresh != null) {
            swipeRefresh.setColorSchemeResources(R.color.primary, R.color.accent_teal);
            swipeRefresh.setOnRefreshListener(() -> {
                String employerId = SessionManager.getInstance(requireContext()).getUserId();
                jobViewModel.loadEmployerJobs(employerId);
                swipeRefresh.postDelayed(() -> {
                    if (swipeRefresh != null) swipeRefresh.setRefreshing(false);
                }, 400);
            });
        }

        jobViewModel = new ViewModelProvider(requireActivity()).get(JobViewModel.class);
        jobViewModel.getMyJobs().observe(getViewLifecycleOwner(), jobs -> {
            updateJobsUi(jobs);
            if (swipeRefresh != null) swipeRefresh.setRefreshing(false);
        });

        // Load only jobs posted by the logged‑in employer
        String employerId = SessionManager.getInstance(requireContext()).getUserId();
        jobViewModel.loadEmployerJobs(employerId);
    }

    private void updateJobsUi(List<Job> jobs) {
        String currentEmployerId = SessionManager.getInstance(requireContext()).getUserId();
        List<Job> list = jobs != null ? jobs : new ArrayList<>();
        List<Job> activeJobs = new ArrayList<>();
        int active = 0;
        int totalForThisEmployer = 0;
        for (Job j : list) {
            // Guarantee that only this employer's jobs are shown
            if (currentEmployerId != null && !currentEmployerId.equalsIgnoreCase(j.getEmployerId())) {
                continue;
            }
            totalForThisEmployer++;
            // Completed jobs are removed from the active job list in employer page
            if (j.getStatus() != JobStatus.COMPLETED) {
                activeJobs.add(j);
            }
            if (j.getStatus() == JobStatus.OPEN || j.getStatus() == JobStatus.ASSIGNED || j.getStatus() == JobStatus.IN_PROGRESS) {
                active++;
            }
        }
        jobAdapter.setJobs(activeJobs);

        tvActiveCount.setText(String.valueOf(active));
        tvTotalCount.setText(String.valueOf(totalForThisEmployer));

        boolean empty = activeJobs.isEmpty();
        layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvJobs.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (jobViewModel != null && getContext() != null) {
            String employerId = SessionManager.getInstance(requireContext()).getUserId();
            jobViewModel.loadEmployerJobs(employerId);
        }
    }
}
