package com.workconnect.app.ui.worker;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.workconnect.app.R;
import com.workconnect.app.model.Job;
import com.workconnect.app.model.JobStatus;
import com.workconnect.app.viewmodel.JobViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MyJobsFragment extends Fragment {

    private JobViewModel jobViewModel;
    private JobAdapter jobAdapter;
    private RecyclerView rvJobs;
    private View layoutEmpty;
    private ChipGroup chipGroup;
    private Chip chipAll, chipApplied, chipAssigned, chipCompleted;
    private SwipeRefreshLayout swipeRefresh;
    private MaterialButton btnBrowse;

    private List<Job> allMyJobs = new ArrayList<>();
    private String currentFilter = "All";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_my_jobs, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvJobs = view.findViewById(R.id.rv_my_jobs);
        layoutEmpty = view.findViewById(R.id.layout_my_jobs_empty);
        chipGroup = view.findViewById(R.id.chip_group_my_jobs);
        swipeRefresh = view.findViewById(R.id.swipe_refresh_my_jobs);
        btnBrowse = view.findViewById(R.id.btn_my_jobs_browse);

        chipAll = view.findViewById(R.id.chip_my_all);
        chipApplied = view.findViewById(R.id.chip_my_applied);
        chipAssigned = view.findViewById(R.id.chip_my_assigned);
        chipCompleted = view.findViewById(R.id.chip_my_completed);

        jobAdapter = new JobAdapter(job -> {
            Intent intent = new Intent(requireContext(), JobDetailActivity.class);
            intent.putExtra(JobDetailActivity.EXTRA_JOB_ID, job.getId());
            startActivity(intent);
        });

        rvJobs.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvJobs.setAdapter(jobAdapter);

        if (btnBrowse != null) {
            btnBrowse.setOnClickListener(v -> {
                if (getActivity() != null) {
                    BottomNavigationView bnv = getActivity().findViewById(R.id.worker_bottom_nav);
                    if (bnv != null) {
                        bnv.setSelectedItemId(R.id.nav_worker_jobs);
                    }
                }
            });
        }

        if (swipeRefresh != null) {
            swipeRefresh.setColorSchemeResources(R.color.primary, R.color.accent_teal);
            swipeRefresh.setOnRefreshListener(() -> {
                jobViewModel.loadMyWorkerJobs();
                swipeRefresh.postDelayed(() -> {
                    if (swipeRefresh != null) swipeRefresh.setRefreshing(false);
                }, 400);
            });
        }

        jobViewModel = new ViewModelProvider(requireActivity()).get(JobViewModel.class);
        jobViewModel.getMyJobs().observe(getViewLifecycleOwner(), jobs -> {
            allMyJobs = jobs != null ? jobs : new ArrayList<>();
            updateChipCounts();
            filterJobs();
            if (swipeRefresh != null) swipeRefresh.setRefreshing(false);
        });

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                currentFilter = "All";
            } else {
                Chip chip = group.findViewById(checkedIds.get(0));
                if (chip != null) {
                    String text = chip.getText().toString();
                    if (text.startsWith("All")) currentFilter = "All";
                    else if (text.startsWith("Applied")) currentFilter = "Applied";
                    else if (text.startsWith("Assigned")) currentFilter = "Assigned";
                    else if (text.startsWith("Completed")) currentFilter = "Completed";
                    else currentFilter = text;
                }
            }
            filterJobs();
        });

        jobViewModel.loadMyWorkerJobs();
    }

    private void updateChipCounts() {
        int total = allMyJobs.size();
        int applied = 0;
        int assigned = 0;
        int completed = 0;
        for (Job j : allMyJobs) {
            if (j.isAppliedByMe()) applied++;
            if (j.getStatus() == JobStatus.ASSIGNED || j.getStatus() == JobStatus.IN_PROGRESS) assigned++;
            if (j.getStatus() == JobStatus.COMPLETED) completed++;
        }
        if (chipAll != null) chipAll.setText(String.format(Locale.getDefault(), "All Jobs (%d)", total));
        if (chipApplied != null) chipApplied.setText(String.format(Locale.getDefault(), "Applied (%d)", applied));
        if (chipAssigned != null) chipAssigned.setText(String.format(Locale.getDefault(), "Assigned (%d)", assigned));
        if (chipCompleted != null) chipCompleted.setText(String.format(Locale.getDefault(), "Completed (%d)", completed));
    }

    private void filterJobs() {
        List<Job> filtered = new ArrayList<>();
        boolean isAll = currentFilter == null
                || currentFilter.equalsIgnoreCase("All")
                || currentFilter.startsWith("All");

        for (Job j : allMyJobs) {
            if (isAll) {
                filtered.add(j);
            } else if (currentFilter.startsWith("Applied")) {
                if (j.isAppliedByMe()) {
                    filtered.add(j);
                }
            } else if (currentFilter.startsWith("Assigned")) {
                if (j.getStatus() == JobStatus.ASSIGNED || j.getStatus() == JobStatus.IN_PROGRESS) {
                    filtered.add(j);
                }
            } else if (currentFilter.startsWith("Completed")) {
                if (j.getStatus() == JobStatus.COMPLETED) {
                    filtered.add(j);
                }
            }
        }

        jobAdapter.setJobs(filtered);
        boolean empty = filtered.isEmpty();
        layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvJobs.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (jobViewModel != null) {
            jobViewModel.loadMyWorkerJobs();
        }
    }
}
