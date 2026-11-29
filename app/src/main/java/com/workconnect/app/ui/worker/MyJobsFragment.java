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

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.workconnect.app.R;
import com.workconnect.app.model.Job;
import com.workconnect.app.model.JobStatus;
import com.workconnect.app.viewmodel.JobViewModel;

import java.util.ArrayList;
import java.util.List;

public class MyJobsFragment extends Fragment {

    private JobViewModel jobViewModel;
    private JobAdapter jobAdapter;
    private RecyclerView rvJobs;
    private View layoutEmpty;
    private ChipGroup chipGroup;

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

        jobAdapter = new JobAdapter(job -> {
            Intent intent = new Intent(requireContext(), JobDetailActivity.class);
            intent.putExtra(JobDetailActivity.EXTRA_JOB_ID, job.getId());
            startActivity(intent);
        });

        rvJobs.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvJobs.setAdapter(jobAdapter);

        jobViewModel = new ViewModelProvider(requireActivity()).get(JobViewModel.class);
        jobViewModel.getMyJobs().observe(getViewLifecycleOwner(), jobs -> {
            allMyJobs = jobs != null ? jobs : new ArrayList<>();
            filterJobs();
        });

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                currentFilter = "All";
            } else {
                Chip chip = group.findViewById(checkedIds.get(0));
                if (chip != null) {
                    currentFilter = chip.getText().toString();
                }
            }
            filterJobs();
        });

        jobViewModel.loadMyWorkerJobs();
    }

    private void filterJobs() {
        List<Job> filtered = new ArrayList<>();
        for (Job j : allMyJobs) {
            if ("All Jobs".equalsIgnoreCase(currentFilter)) {
                filtered.add(j);
            } else if ("Applied".equalsIgnoreCase(currentFilter) && j.isAppliedByMe()) {
                filtered.add(j);
            } else if ("Assigned".equalsIgnoreCase(currentFilter) && j.getStatus() == JobStatus.ASSIGNED) {
                filtered.add(j);
            } else if ("Completed".equalsIgnoreCase(currentFilter) && j.getStatus() == JobStatus.COMPLETED) {
                filtered.add(j);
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
