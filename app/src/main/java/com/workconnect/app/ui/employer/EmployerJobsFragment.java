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

import com.workconnect.app.R;
import com.workconnect.app.model.Job;
import com.workconnect.app.model.JobStatus;
import com.workconnect.app.ui.worker.JobAdapter;
import com.workconnect.app.ui.worker.JobDetailActivity;
import com.workconnect.app.viewmodel.JobViewModel;

import java.util.ArrayList;
import java.util.List;

public class EmployerJobsFragment extends Fragment {

    private JobViewModel jobViewModel;
    private JobAdapter jobAdapter;
    private RecyclerView rvJobs;
    private View layoutEmpty;
    private TextView tvActiveCount, tvTotalCount;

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

        jobAdapter = new JobAdapter(job -> {
            Intent intent = new Intent(requireContext(), JobDetailActivity.class);
            intent.putExtra(JobDetailActivity.EXTRA_JOB_ID, job.getId());
            startActivity(intent);
        });

        rvJobs.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvJobs.setAdapter(jobAdapter);

        jobViewModel = new ViewModelProvider(requireActivity()).get(JobViewModel.class);
        jobViewModel.getMyJobs().observe(getViewLifecycleOwner(), this::updateJobsUi);

        jobViewModel.loadEmployerJobs();
    }

    private void updateJobsUi(List<Job> jobs) {
        List<Job> list = jobs != null ? jobs : new ArrayList<>();
        jobAdapter.setJobs(list);

        int active = 0;
        for (Job j : list) {
            if (j.getStatus() == JobStatus.OPEN || j.getStatus() == JobStatus.ASSIGNED) {
                active++;
            }
        }
        tvActiveCount.setText(String.valueOf(active));
        tvTotalCount.setText(String.valueOf(list.size()));

        boolean empty = list.isEmpty();
        layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvJobs.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (jobViewModel != null) {
            jobViewModel.loadEmployerJobs();
        }
    }
}
