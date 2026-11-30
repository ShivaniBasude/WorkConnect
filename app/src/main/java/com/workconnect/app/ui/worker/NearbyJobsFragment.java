package com.workconnect.app.ui.worker;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.workconnect.app.R;
import com.workconnect.app.data.MockData;
import com.workconnect.app.model.Job;
import com.workconnect.app.viewmodel.JobViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class NearbyJobsFragment extends Fragment {

    private JobViewModel jobViewModel;
    private JobAdapter jobAdapter;
    private RecyclerView rvJobs;
    private View layoutEmptyState;
    private EditText etSearch;
    private ImageView btnClearSearch;
    private ChipGroup chipGroup;
    private View scrollFilterChips;
    private SwipeRefreshLayout swipeRefresh;
    private MaterialButton btnResetFilters;

    // View Mode Toggle & Shimmer
    private MaterialButtonToggleGroup toggleGroupViewMode;
    private View layoutShimmerContainer;

    // Radar Map View & Pins
    private View layoutRadarMapView;
    private TextView radarPinJob1, radarPinJob2, radarPinJob3, radarPinJob4;
    private MaterialCardView cardRadarPreview;
    private TextView tvRadarSkill, tvRadarAiBadge, tvRadarTitle, tvRadarBudget, tvRadarDistance;
    private MaterialButton btnViewRadarJob;
    private ImageView btnCloseRadarPreview;

    private List<Job> originalJobsList = new ArrayList<>();
    private String selectedSkill = "All";
    private Job selectedRadarJob = null;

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
        setupViewModeToggle();
        setupRadarMap();
    }

    private void initViews(View view) {
        rvJobs = view.findViewById(R.id.rv_nearby_jobs);
        layoutEmptyState = view.findViewById(R.id.layout_empty_state);
        etSearch = view.findViewById(R.id.et_search_jobs);
        btnClearSearch = view.findViewById(R.id.btn_clear_search);
        chipGroup = view.findViewById(R.id.chip_group_skills);
        scrollFilterChips = view.findViewById(R.id.scroll_filter_chips);
        swipeRefresh = view.findViewById(R.id.swipe_refresh_nearby_jobs);
        btnResetFilters = view.findViewById(R.id.btn_reset_filters);

        // Toggle & Shimmer
        toggleGroupViewMode = view.findViewById(R.id.toggle_group_view_mode);
        layoutShimmerContainer = view.findViewById(R.id.layout_shimmer_container);

        // Radar Map
        layoutRadarMapView = view.findViewById(R.id.layout_radar_map_view);
        radarPinJob1 = view.findViewById(R.id.radar_pin_job1);
        radarPinJob2 = view.findViewById(R.id.radar_pin_job2);
        radarPinJob3 = view.findViewById(R.id.radar_pin_job3);
        radarPinJob4 = view.findViewById(R.id.radar_pin_job4);
        cardRadarPreview = view.findViewById(R.id.card_radar_job_preview);
        tvRadarSkill = view.findViewById(R.id.tv_radar_skill);
        tvRadarAiBadge = view.findViewById(R.id.tv_radar_ai_badge);
        tvRadarTitle = view.findViewById(R.id.tv_radar_title);
        tvRadarBudget = view.findViewById(R.id.tv_radar_budget);
        tvRadarDistance = view.findViewById(R.id.tv_radar_distance);
        btnViewRadarJob = view.findViewById(R.id.btn_view_radar_job);
        btnCloseRadarPreview = view.findViewById(R.id.btn_close_radar_preview);

        if (btnClearSearch != null) {
            btnClearSearch.setOnClickListener(v -> etSearch.setText(""));
        }

        if (btnResetFilters != null) {
            btnResetFilters.setOnClickListener(v -> {
                etSearch.setText("");
                chipGroup.check(R.id.chip_all);
                selectedSkill = "All";
                applyCurrentFilters();
            });
        }

        if (swipeRefresh != null) {
            swipeRefresh.setColorSchemeResources(R.color.primary, R.color.accent_teal);
            swipeRefresh.setOnRefreshListener(() -> {
                showSkeletonShimmer();
                jobViewModel.loadNearbyJobs();
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    hideSkeletonShimmer();
                    if (swipeRefresh != null) swipeRefresh.setRefreshing(false);
                }, 550);
            });
        }
    }

    private void showSkeletonShimmer() {
        if (layoutShimmerContainer != null) layoutShimmerContainer.setVisibility(View.VISIBLE);
        if (rvJobs != null) rvJobs.setVisibility(View.GONE);
        if (layoutEmptyState != null) layoutEmptyState.setVisibility(View.GONE);
    }

    private void hideSkeletonShimmer() {
        if (layoutShimmerContainer != null) layoutShimmerContainer.setVisibility(View.GONE);
        applyCurrentFilters();
    }

    private void setupViewModeToggle() {
        if (toggleGroupViewMode != null) {
            toggleGroupViewMode.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
                if (!isChecked) return;

                if (checkedId == R.id.btn_toggle_map) {
                    // Switch to Radar Map Mode
                    if (scrollFilterChips != null) scrollFilterChips.setVisibility(View.GONE);
                    if (swipeRefresh != null) swipeRefresh.setVisibility(View.GONE);
                    if (layoutRadarMapView != null) {
                        layoutRadarMapView.setVisibility(View.VISIBLE);
                        layoutRadarMapView.setAlpha(0f);
                        layoutRadarMapView.animate().alpha(1f).setDuration(250).start();
                    }
                } else {
                    // Switch to List View Mode
                    if (scrollFilterChips != null) scrollFilterChips.setVisibility(View.VISIBLE);
                    if (swipeRefresh != null) swipeRefresh.setVisibility(View.VISIBLE);
                    if (layoutRadarMapView != null) layoutRadarMapView.setVisibility(View.GONE);
                }
            });
        }
    }

    private void setupRadarMap() {
        if (radarPinJob1 != null) {
            radarPinJob1.setOnClickListener(v -> selectRadarJob("job_1", radarPinJob1));
        }
        if (radarPinJob2 != null) {
            radarPinJob2.setOnClickListener(v -> selectRadarJob("job_2", radarPinJob2));
        }
        if (radarPinJob3 != null) {
            radarPinJob3.setOnClickListener(v -> selectRadarJob("job_3", radarPinJob3));
        }
        if (radarPinJob4 != null) {
            radarPinJob4.setOnClickListener(v -> selectRadarJob("job_4", radarPinJob4));
        }

        if (btnCloseRadarPreview != null) {
            btnCloseRadarPreview.setOnClickListener(v -> {
                if (cardRadarPreview != null) cardRadarPreview.setVisibility(View.GONE);
                resetRadarPins();
            });
        }

        if (btnViewRadarJob != null) {
            btnViewRadarJob.setOnClickListener(v -> {
                if (selectedRadarJob != null) {
                    Intent intent = new Intent(requireContext(), JobDetailActivity.class);
                    intent.putExtra(JobDetailActivity.EXTRA_JOB_ID, selectedRadarJob.getId());
                    startActivity(intent);
                }
            });
        }
    }

    private void selectRadarJob(String jobId, TextView selectedPin) {
        Job job = MockData.getJobById(jobId);
        if (job == null) return;

        selectedRadarJob = job;
        resetRadarPins();

        // Highlight selected pin
        selectedPin.setBackgroundResource(R.drawable.bg_radar_pin_selected);
        selectedPin.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
        selectedPin.animate().scaleX(1.15f).scaleY(1.15f).setDuration(180).start();

        // Populate and display floating preview card
        tvRadarSkill.setText(job.getSkill());
        tvRadarAiBadge.setText(String.format(Locale.getDefault(), "✦ %d%% AI Match", job.getAiMatchScore()));
        tvRadarTitle.setText(job.getTitle());
        tvRadarBudget.setText(String.format(Locale.getDefault(), "₹%.0f", job.getBudget()));
        tvRadarDistance.setText(String.format(Locale.getDefault(), "📍 %.1f km away", job.getDistanceKm()));

        if (cardRadarPreview != null) {
            cardRadarPreview.setVisibility(View.VISIBLE);
            cardRadarPreview.setTranslationY(80f);
            cardRadarPreview.setAlpha(0f);
            cardRadarPreview.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(220)
                    .start();
        }
    }

    private void resetRadarPins() {
        TextView[] pins = new TextView[]{radarPinJob1, radarPinJob2, radarPinJob3, radarPinJob4};
        for (TextView pin : pins) {
            if (pin != null) {
                pin.setBackgroundResource(R.drawable.bg_radar_pin);
                pin.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary));
                pin.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150).start();
            }
        }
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

        jobViewModel.getNearbyJobs().observe(getViewLifecycleOwner(), jobs -> {
            originalJobsList = jobs != null ? jobs : new ArrayList<>();
            applyCurrentFilters();
            if (swipeRefresh != null) swipeRefresh.setRefreshing(false);
        });

        showSkeletonShimmer();
        jobViewModel.loadNearbyJobs();
        new Handler(Looper.getMainLooper()).postDelayed(this::hideSkeletonShimmer, 450);
    }

    private void setupFilters() {
        // Text search listener
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (btnClearSearch != null) {
                    btnClearSearch.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                }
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
                    (job.getSkill() != null && job.getSkill().toLowerCase().contains(query)) ||
                    (job.getAddress() != null && job.getAddress().toLowerCase().contains(query)) ||
                    (job.getEmployerName() != null && job.getEmployerName().toLowerCase().contains(query));

            if (matchesSkill && matchesQuery) {
                filtered.add(job);
            }
        }

        jobAdapter.setJobs(filtered);
        boolean isEmpty = filtered.isEmpty();
        if (layoutEmptyState != null) layoutEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        if (rvJobs != null) rvJobs.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (jobViewModel != null) {
            jobViewModel.loadNearbyJobs();
        }
    }
}
