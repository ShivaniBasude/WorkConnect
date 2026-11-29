package com.workconnect.app.ui.worker;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.workconnect.app.R;
import com.workconnect.app.data.SessionManager;
import com.workconnect.app.model.WorkerProfile;
import com.workconnect.app.ui.auth.LoginActivity;
import com.workconnect.app.viewmodel.ProfileViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WorkerProfileFragment extends Fragment {

    private TextView tvName, tvRatingText, tvLocationCoords;
    private RatingBar ratingBar;
    private MaterialSwitch switchAvailability;
    private ChipGroup chipGroupSkills;
    private TextInputEditText etRate;
    private MaterialButton btnUseLocation, btnSaveProfile, btnLogout;

    private ProfileViewModel profileViewModel;
    private WorkerProfile currentProfile;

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
    }

    private void initViews(View view) {
        tvName = view.findViewById(R.id.tv_profile_name);
        tvRatingText = view.findViewById(R.id.tv_profile_rating_text);
        tvLocationCoords = view.findViewById(R.id.tv_location_coords);
        ratingBar = view.findViewById(R.id.rating_bar_worker);
        switchAvailability = view.findViewById(R.id.switch_availability);
        chipGroupSkills = view.findViewById(R.id.chip_group_worker_skills);
        etRate = view.findViewById(R.id.et_profile_rate);
        btnUseLocation = view.findViewById(R.id.btn_use_location);
        btnSaveProfile = view.findViewById(R.id.btn_save_profile);
        btnLogout = view.findViewById(R.id.btn_profile_logout);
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
        tvName.setText(profile.getName());
        ratingBar.setRating(profile.getRating());
        tvRatingText.setText(String.format(Locale.getDefault(), "%.2f / 5.0 (Verified)", profile.getRating()));
        etRate.setText(String.format(Locale.getDefault(), "%.0f", profile.getHourlyRate()));
        switchAvailability.setChecked(profile.isAvailable());

        if (profile.getLatitude() != 0 && profile.getLongitude() != 0) {
            tvLocationCoords.setText(String.format(Locale.getDefault(),
                    "GPS: %.4f° N, %.4f° E (Koramangala, Bengaluru)",
                    profile.getLatitude(), profile.getLongitude()));
        }

        // Set skill chips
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
        btnUseLocation.setOnClickListener(v -> {
            // Mock Location fetch
            double mockLat = 12.9352;
            double mockLng = 77.6245;
            tvLocationCoords.setText(String.format(Locale.getDefault(),
                    "GPS: %.4f° N, %.4f° E (Detected via GPS)", mockLat, mockLng));
            Toast.makeText(requireContext(), "Location updated: Koramangala", Toast.LENGTH_SHORT).show();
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
        });

        btnLogout.setOnClickListener(v -> {
            SessionManager.getInstance(requireContext()).logout();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
