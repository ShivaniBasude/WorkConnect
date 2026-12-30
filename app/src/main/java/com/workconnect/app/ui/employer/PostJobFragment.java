package com.workconnect.app.ui.employer;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.workconnect.app.R;
import com.workconnect.app.data.SessionManager;
import com.workconnect.app.model.Job;
import com.workconnect.app.model.JobStatus;
import com.workconnect.app.util.LocationHelper;
import com.workconnect.app.viewmodel.JobViewModel;

import java.util.Calendar;
import java.util.Locale;

public class PostJobFragment extends Fragment {

    private TextInputLayout tilTitle, tilSkill, tilDesc, tilBudget, tilLocation;
    private TextInputEditText etTitle, etDesc, etBudget, etDate, etTime, etLocation;
    private AutoCompleteTextView actvSkill;
    private MaterialButton btnPickLocation, btnSubmitPostJob;

    private JobViewModel jobViewModel;
    private double pickedLatitude = 12.9716;
    private double pickedLongitude = 77.5946;

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fine = result.get(Manifest.permission.ACCESS_FINE_LOCATION);
                Boolean coarse = result.get(Manifest.permission.ACCESS_COARSE_LOCATION);
                if (Boolean.TRUE.equals(fine) || Boolean.TRUE.equals(coarse)) {
                    fetchLiveJobLocation();
                } else if (isAdded()) {
                    Toast.makeText(requireContext(), "Location permission denied. Please enter address manually.", Toast.LENGTH_SHORT).show();
                }
            });

    private static final String[] AVAILABLE_SKILLS = new String[]{
            "Electrician", "Plumber", "Driver", "Carpenter", "AC Technician", "Painter", "Appliance Repair"
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_post_job, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupDropdown();
        setupDateTimePickers();
        setupListeners();

        jobViewModel = new ViewModelProvider(requireActivity()).get(JobViewModel.class);
    }

    private void initViews(View view) {
        tilTitle = view.findViewById(R.id.til_post_title);
        tilSkill = view.findViewById(R.id.til_post_skill);
        tilDesc = view.findViewById(R.id.til_post_desc);
        tilBudget = view.findViewById(R.id.til_post_budget);
        tilLocation = view.findViewById(R.id.til_post_location);

        etTitle = view.findViewById(R.id.et_post_title);
        actvSkill = view.findViewById(R.id.actv_post_skill);
        etDesc = view.findViewById(R.id.et_post_desc);
        etBudget = view.findViewById(R.id.et_post_budget);
        etDate = view.findViewById(R.id.et_post_date);
        etTime = view.findViewById(R.id.et_post_time);
        etLocation = view.findViewById(R.id.et_post_location);

        btnPickLocation = view.findViewById(R.id.btn_pick_location);
        btnSubmitPostJob = view.findViewById(R.id.btn_submit_post_job);
    }

    private void setupDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                AVAILABLE_SKILLS
        );
        actvSkill.setAdapter(adapter);
    }

    private void setupDateTimePickers() {
        Calendar calendar = Calendar.getInstance();

        etDate.setOnClickListener(v -> {
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePicker = new DatePickerDialog(requireContext(), (view, y, m, d) -> {
                String selected = String.format(Locale.getDefault(), "%02d/%02d/%d", d, m + 1, y);
                etDate.setText(selected);
            }, year, month, day);
            datePicker.show();
        });

        etTime.setOnClickListener(v -> {
            int hour = calendar.get(Calendar.HOUR_OF_DAY);
            int minute = calendar.get(Calendar.MINUTE);

            TimePickerDialog timePicker = new TimePickerDialog(requireContext(), (view, h, min) -> {
                String ampm = h >= 12 ? "PM" : "AM";
                int formattedHour = h > 12 ? h - 12 : (h == 0 ? 12 : h);
                String selected = String.format(Locale.getDefault(), "%02d:%02d %s", formattedHour, min, ampm);
                etTime.setText(selected);
            }, hour, minute, false);
            timePicker.show();
        });
    }

    private void setupListeners() {
        btnPickLocation.setOnClickListener(v -> {
            if (LocationHelper.hasLocationPermission(requireContext())) {
                fetchLiveJobLocation();
            } else {
                locationPermissionLauncher.launch(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                });
            }
        });

        btnSubmitPostJob.setOnClickListener(v -> {
            String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
            String skill = actvSkill.getText() != null ? actvSkill.getText().toString().trim() : "";
            String desc = etDesc.getText() != null ? etDesc.getText().toString().trim() : "";
            String budgetStr = etBudget.getText() != null ? etBudget.getText().toString().trim() : "";
            String date = etDate.getText() != null ? etDate.getText().toString().trim() : "";
            String time = etTime.getText() != null ? etTime.getText().toString().trim() : "";
            String location = etLocation.getText() != null ? etLocation.getText().toString().trim() : "";

            if (title.isEmpty()) {
                tilTitle.setError("Job title is required");
                return;
            } else {
                tilTitle.setError(null);
            }

            if (desc.isEmpty()) {
                tilDesc.setError("Job description is required");
                return;
            } else {
                tilDesc.setError(null);
            }

            if (budgetStr.isEmpty()) {
                tilBudget.setError("Budget is required");
                return;
            } else {
                tilBudget.setError(null);
            }

            double budget = 0;
            try {
                budget = Double.parseDouble(budgetStr);
            } catch (NumberFormatException e) {
                tilBudget.setError("Invalid budget amount");
                return;
            }

            SessionManager session = SessionManager.getInstance(requireContext());
            String employerName = session.getUserName();
            String employerId = session.getUserId();

            Job newJob = new Job(
                    "job_" + System.currentTimeMillis(),
                    title,
                    skill,
                    desc,
                    budget,
                    1.5,
                    date + ", " + time,
                    JobStatus.OPEN,
                    employerId,
                    employerName,
                    4.9f,
                    location,
                    pickedLatitude,
                    pickedLongitude,
                    false
            );

            jobViewModel.postJob(newJob);

            Toast.makeText(requireContext(), "Job posted successfully!", Toast.LENGTH_LONG).show();

            // Clear inputs
            etTitle.setText("");
            etDesc.setText("");
            etBudget.setText("");
        });
    }

    private void fetchLiveJobLocation() {
        if (!isAdded()) return;
        btnPickLocation.setEnabled(false);
        btnPickLocation.setText("Locating...");
        LocationHelper.fetchCurrentLocation(requireContext(), new LocationHelper.LocationCallback() {
            @Override
            public void onLocationResult(double latitude, double longitude, String resolvedAddress) {
                if (!isAdded()) return;
                btnPickLocation.setEnabled(true);
                btnPickLocation.setText(R.string.pick_location);
                pickedLatitude = latitude;
                pickedLongitude = longitude;
                etLocation.setText(resolvedAddress);
                Toast.makeText(requireContext(), "Detected GPS location: " + resolvedAddress, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onLocationError(String errorMessage) {
                if (!isAdded()) return;
                btnPickLocation.setEnabled(true);
                btnPickLocation.setText(R.string.pick_location);
                Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }
}
