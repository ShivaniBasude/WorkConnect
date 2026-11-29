package com.workconnect.app.ui.worker;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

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
import com.workconnect.app.viewmodel.JobViewModel;

import java.util.ArrayList;
import java.util.List;

public class NearbyJobsFragment extends Fragment {

    private JobViewModel jobViewModel;
    private JobAdapter jobAdapter;
    private RecyclerView rvJobs;
    private ProgressBar progressBar;
    private View layoutEmptyState;
    private EditText etSearch;
    private ChipGroup chipGroup;

    private List<Job> originalJobsList = new ArrayList<>();
    private String selectedSkill = "All";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_nearby_jobs, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupRecyclerView();
        setupViewModel();
        setupFilters();
    }

    private void initViews(View view) {
        rvJobs = view.findViewById(R.id.rv_nearby_jobs);
        progressBar = view.findViewById(R.id.pb_nearby_jobs);
        layoutEmptyState = view.findViewById(R.id.layout_empty_state);
        etSearch = view.findViewById(R.id.et_search_jobs);
        chipGroup = view.findViewById(R.id.chip_group_skills);
    }

    private void setupRecyclerView() {
        jobAdapter = new JobAdapter(job -> {
            Intent intent = new Intent(requireContext(), JobDetailActivity.class);
            intent.putExtra(JobDetailActivity.EXTRA_JOB_ID, job.getId());
            startActivity(intent);
        });

        rvJobs.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvJobs.setAdapter(jobAdapter);
    }

    private void setupViewModel() {
        jobViewModel = new ViewModelProvider(requireActivity()).get(JobViewModel.class);

        jobViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        jobViewModel.getNearbyJobs().observe(getViewLifecycleOwner(), jobs -> {
            originalJobsList = jobs != null ? jobs : new ArrayList<>();
            applyCurrentFilters();
        });

        jobViewModel.loadNearbyJobs();
    }

    private void setupFilters() {
        // Text search listener
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyCurrentFilters();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Chip selection listener
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                selectedSkill = "All";
            } else {
                int id = checkedIds.get(0);
                Chip chip = group.findViewById(id);
                if (chip != null) {
                    String text = chip.getText().toString();
                    selectedSkill = text.startsWith("All") ? "All" : text;
                }
            }
            applyCurrentFilters();
        });
    }

    private void applyCurrentFilters() {
        String query = etSearch.getText() != null ? etSearch.getText().toString().trim().toLowerCase() : "";
        List<Job> filtered = new ArrayList<>();

        for (Job job : originalJobsList) {
            boolean matchesSkill = "All".equalsIgnoreCase(selectedSkill) ||
                    (job.getSkill() != null && job.getSkill().equalsIgnoreCase(selectedSkill));

            boolean matchesQuery = query.isEmpty() ||
                    (job.getTitle() != null && job.getTitle().toLowerCase().contains(query)) ||
                    (job.getDescription() != null && job.getDescription().toLowerCase().contains(query)) ||
                    (job.getSkill() != null && job.getSkill().toLowerCase().contains(query));

            if (matchesSkill && matchesQuery) {
                filtered.add(job);
            }
        }

        jobAdapter.setJobs(filtered);
        boolean isEmpty = filtered.isEmpty();
        layoutEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        rvJobs.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (jobViewModel != null) {
            jobViewModel.loadNearbyJobs();
        }
    }
}
