package com.workconnect.app.ui.worker;

import android.Manifest;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.workconnect.app.R;
import com.workconnect.app.data.SessionManager;
import com.workconnect.app.model.WorkerProfile;
import com.workconnect.app.ui.auth.LoginActivity;
import com.workconnect.app.util.LocationHelper;
import com.workconnect.app.viewmodel.ProfileViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WorkerProfileFragment extends Fragment {

    // Header Views
    private TextView tvName, tvRatingText;
    private RatingBar ratingBar;
    private MaterialButton btnEditProfile;

    // Edit Mode Banner
    private MaterialCardView cardEditBanner;

    // View Mode Container & Views
    private View layoutViewMode;
    private TextView tvViewCompletedCount, tvViewRatingScore;
    private TextView tvViewHourlyRate, tvViewAvailabilityStatus, tvViewLocation;
    private ChipGroup chipGroupViewSkills;

    // Edit Mode Container & Views
    private View layoutEditMode;
    private MaterialSwitch switchAvailability;
    private TextInputEditText etRate;
    private ChipGroup chipGroupSkills;
    private TextView tvLocationCoords;
    private MaterialButton btnUseLocation, btnCancelEdit, btnSaveProfile;

    // Global
    private MaterialButton btnLogout;
    private ProfileViewModel profileViewModel;
    private WorkerProfile currentProfile;
    private boolean isEditMode = false;
    private String lastDetectedAddress = "Koramangala, Bengaluru";

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fine = result.get(Manifest.permission.ACCESS_FINE_LOCATION);
                Boolean coarse = result.get(Manifest.permission.ACCESS_COARSE_LOCATION);
                if (Boolean.TRUE.equals(fine) || Boolean.TRUE.equals(coarse)) {
                    fetchLiveLocation();
                } else if (isAdded()) {
                    Toast.makeText(requireContext(), "Location permission denied. Cannot detect live GPS.", Toast.LENGTH_SHORT).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_worker_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupViewModel();
        setupListeners();
        setEditMode(false);
    }

    private void initViews(View view) {
        // Header
        tvName = view.findViewById(R.id.tv_profile_name);
        tvRatingText = view.findViewById(R.id.tv_profile_rating_text);
        ratingBar = view.findViewById(R.id.rating_bar_worker);
        btnEditProfile = view.findViewById(R.id.btn_edit_worker_profile);

        // Edit Banner
        cardEditBanner = view.findViewById(R.id.card_worker_edit_banner);

        // View Mode
        layoutViewMode = view.findViewById(R.id.layout_worker_view_mode);
        tvViewCompletedCount = view.findViewById(R.id.tv_view_completed_count);
        tvViewRatingScore = view.findViewById(R.id.tv_view_rating_score);
        tvViewHourlyRate = view.findViewById(R.id.tv_view_hourly_rate);
        tvViewAvailabilityStatus = view.findViewById(R.id.tv_view_availability_status);
        tvViewLocation = view.findViewById(R.id.tv_view_location);
        chipGroupViewSkills = view.findViewById(R.id.chip_group_view_skills);

        // Edit Mode
        layoutEditMode = view.findViewById(R.id.layout_worker_edit_mode);
        switchAvailability = view.findViewById(R.id.switch_availability);
        etRate = view.findViewById(R.id.et_profile_rate);
        chipGroupSkills = view.findViewById(R.id.chip_group_worker_skills);
        tvLocationCoords = view.findViewById(R.id.tv_location_coords);
        btnUseLocation = view.findViewById(R.id.btn_use_location);
        btnCancelEdit = view.findViewById(R.id.btn_cancel_worker_edit);
        btnSaveProfile = view.findViewById(R.id.btn_save_profile);

        // General
        btnLogout = view.findViewById(R.id.btn_profile_logout);
    }

    private void setEditMode(boolean enable) {
        this.isEditMode = enable;

        // Toggle edit mode banner and containers
        if (cardEditBanner != null) {
            cardEditBanner.setVisibility(enable ? View.VISIBLE : View.GONE);
        }
        if (layoutViewMode != null) {
            layoutViewMode.setVisibility(enable ? View.GONE : View.VISIBLE);
        }
        if (layoutEditMode != null) {
            layoutEditMode.setVisibility(enable ? View.VISIBLE : View.GONE);
        }
        if (btnEditProfile != null) {
            btnEditProfile.setVisibility(enable ? View.GONE : View.VISIBLE);
        }
    }

    private void setupViewModel() {
        profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        profileViewModel.getWorkerProfile().observe(getViewLifecycleOwner(), profile -> {
            if (profile != null) {
                currentProfile = profile;
                bindProfile(profile);
            }
        });

        profileViewModel.getSaveMessage().observe(getViewLifecycleOwner(), message -> {
            if (message != null && !message.isEmpty()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });

        profileViewModel.loadProfile();
    }

    private void bindProfile(WorkerProfile profile) {
        // Header
        tvName.setText(profile.getName());
        ratingBar.setRating(profile.getRating());
        tvRatingText.setText(String.format(Locale.getDefault(), "%.2f / 5.0 (42 reviews)", profile.getRating()));

        // View Mode Data
        if (tvViewRatingScore != null) {
            tvViewRatingScore.setText(String.format(Locale.getDefault(), "%.2f ★", profile.getRating()));
        }
        if (tvViewHourlyRate != null) {
            tvViewHourlyRate.setText(String.format(Locale.getDefault(), "₹%.0f / hr", profile.getHourlyRate()));
        }
        if (tvViewAvailabilityStatus != null) {
            if (profile.isAvailable()) {
                tvViewAvailabilityStatus.setText("🟢 Available for Immediate Gigs");
                tvViewAvailabilityStatus.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.status_completed_bg));
                tvViewAvailabilityStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_completed));
            } else {
                tvViewAvailabilityStatus.setText("⚪ Currently Busy / Offline");
                tvViewAvailabilityStatus.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.status_cancelled_bg));
                tvViewAvailabilityStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_cancelled));
            }
        }
        if (tvViewLocation != null) {
            tvViewLocation.setText(String.format(Locale.getDefault(),
                    "GPS: %.4f° N, %.4f° E (%s)",
                    profile.getLatitude() != 0 ? profile.getLatitude() : 12.9352,
                    profile.getLongitude() != 0 ? profile.getLongitude() : 77.6245,
                    lastDetectedAddress));
        }

        // View Mode Skills (Populate clean read-only chips)
        if (chipGroupViewSkills != null) {
            chipGroupViewSkills.removeAllViews();
            List<String> skills = profile.getSkills();
            if (skills != null && !skills.isEmpty()) {
                for (String skill : skills) {
                    Chip chip = new Chip(requireContext());
                    chip.setText(skill);
                    chip.setCheckable(false);
                    chip.setClickable(false);
                    chip.setFocusable(false);
                    chip.setChipBackgroundColorResource(R.color.primary_container);
                    chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary));
                    chipGroupViewSkills.addView(chip);
                }
            } else {
                Chip chip = new Chip(requireContext());
                chip.setText("No skills selected");
                chip.setCheckable(false);
                chip.setClickable(false);
                chipGroupViewSkills.addView(chip);
            }
        }

        // Edit Mode Form Data
        etRate.setText(String.format(Locale.getDefault(), "%.0f", profile.getHourlyRate()));
        switchAvailability.setChecked(profile.isAvailable());

        if (profile.getLatitude() != 0 && profile.getLongitude() != 0) {
            tvLocationCoords.setText(String.format(Locale.getDefault(),
                    "GPS: %.4f° N, %.4f° E (%s)",
                    profile.getLatitude(), profile.getLongitude(), lastDetectedAddress));
        }

        // Edit Mode Skill chips selection
        List<String> skills = profile.getSkills();
        for (int i = 0; i < chipGroupSkills.getChildCount(); i++) {
            View child = chipGroupSkills.getChildAt(i);
            if (child instanceof Chip) {
                Chip chip = (Chip) child;
                chip.setChecked(skills != null && skills.contains(chip.getText().toString()));
            }
        }
    }

    private void setupListeners() {
        if (btnEditProfile != null) {
            btnEditProfile.setOnClickListener(v -> {
                setEditMode(true);
                Toast.makeText(requireContext(), "Edit mode active — modify details below", Toast.LENGTH_SHORT).show();
            });
        }

        if (btnCancelEdit != null) {
            btnCancelEdit.setOnClickListener(v -> {
                if (currentProfile != null) {
                    bindProfile(currentProfile);
                }
                setEditMode(false);
                Toast.makeText(requireContext(), "Edits cancelled", Toast.LENGTH_SHORT).show();
            });
        }

        btnUseLocation.setOnClickListener(v -> {
            if (LocationHelper.hasLocationPermission(requireContext())) {
                fetchLiveLocation();
            } else {
                locationPermissionLauncher.launch(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                });
            }
        });

        btnSaveProfile.setOnClickListener(v -> {
            if (currentProfile == null) return;

            String rateStr = etRate.getText() != null ? etRate.getText().toString().trim() : "0";
            double rate = 0;
            try {
                rate = Double.parseDouble(rateStr);
            } catch (NumberFormatException ignored) {}

            List<String> selectedSkills = new ArrayList<>();
            for (int i = 0; i < chipGroupSkills.getChildCount(); i++) {
                View child = chipGroupSkills.getChildAt(i);
                if (child instanceof Chip) {
                    Chip chip = (Chip) child;
                    if (chip.isChecked()) {
                        selectedSkills.add(chip.getText().toString());
                    }
                }
            }

            currentProfile.setHourlyRate(rate);
            currentProfile.setAvailable(switchAvailability.isChecked());
            currentProfile.setSkills(selectedSkills);

            profileViewModel.updateProfile(currentProfile);
            setEditMode(false);
        });

        btnLogout.setOnClickListener(v -> {
            SessionManager.getInstance(requireContext()).logout();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void fetchLiveLocation() {
        if (!isAdded()) return;
        btnUseLocation.setEnabled(false);
        btnUseLocation.setText("Detecting...");
        LocationHelper.fetchCurrentLocation(requireContext(), new LocationHelper.LocationCallback() {
            @Override
            public void onLocationResult(double latitude, double longitude, String resolvedAddress) {
                if (!isAdded()) return;
                btnUseLocation.setEnabled(true);
                btnUseLocation.setText(R.string.use_my_location);
                lastDetectedAddress = resolvedAddress;

                if (currentProfile != null) {
                    currentProfile.setLatitude(latitude);
                    currentProfile.setLongitude(longitude);
                }

                String formatted = String.format(Locale.getDefault(),
                        "GPS: %.4f° N, %.4f° E (%s)", latitude, longitude, resolvedAddress);
                tvLocationCoords.setText(formatted);
                if (tvViewLocation != null) {
                    tvViewLocation.setText(formatted);
                }
                Toast.makeText(requireContext(), "Live GPS updated: " + resolvedAddress, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onLocationError(String errorMessage) {
                if (!isAdded()) return;
                btnUseLocation.setEnabled(true);
                btnUseLocation.setText(R.string.use_my_location);
                Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }
}
