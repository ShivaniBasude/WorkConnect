package com.workconnect.app.ui.employer;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.workconnect.app.R;
import com.workconnect.app.data.SessionManager;
import com.workconnect.app.ui.auth.LoginActivity;

public class EmployerProfileFragment extends Fragment {

    private TextView tvName, tvPhone, tvEmail, tvCompany, tvAddress;
    private View cardViewDetails, cardEditForm;
    private MaterialButton btnEditProfile, btnCancelEdit, btnSaveProfile, btnLogout;
    private TextInputEditText etEditName, etEditPhone, etEditCompany, etEditAddress;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_employer_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        populateData();
        setupListeners();
        setEditMode(false);
    }

    private void initViews(View view) {
        tvName = view.findViewById(R.id.tv_employer_profile_name);
        tvPhone = view.findViewById(R.id.tv_employer_profile_phone);
        tvEmail = view.findViewById(R.id.tv_employer_profile_email);
        tvCompany = view.findViewById(R.id.tv_employer_company);
        tvAddress = view.findViewById(R.id.tv_employer_address);

        cardViewDetails = view.findViewById(R.id.card_employer_view_details);
        cardEditForm = view.findViewById(R.id.card_employer_edit_form);

        btnEditProfile = view.findViewById(R.id.btn_edit_employer_profile);
        btnCancelEdit = view.findViewById(R.id.btn_employer_cancel_edit);
        btnSaveProfile = view.findViewById(R.id.btn_employer_save_profile);
        btnLogout = view.findViewById(R.id.btn_employer_logout);

        etEditName = view.findViewById(R.id.et_employer_edit_name);
        etEditPhone = view.findViewById(R.id.et_employer_edit_phone);
        etEditCompany = view.findViewById(R.id.et_employer_edit_company);
        etEditAddress = view.findViewById(R.id.et_employer_edit_address);
    }

    private void populateData() {
        SessionManager session = SessionManager.getInstance(requireContext());
        tvName.setText(session.getUserName());
        tvEmail.setText(session.getUserEmail());
        tvPhone.setText(session.getUserPhone());
        tvCompany.setText(session.getCompanyName());
        tvAddress.setText(session.getOfficeAddress());

        etEditName.setText(session.getUserName());
        etEditPhone.setText(session.getUserPhone());
        etEditCompany.setText(session.getCompanyName());
        etEditAddress.setText(session.getOfficeAddress());
    }

    private void setEditMode(boolean enable) {
        if (cardEditForm != null) {
            cardEditForm.setVisibility(enable ? View.VISIBLE : View.GONE);
        }
        if (cardViewDetails != null) {
            cardViewDetails.setVisibility(enable ? View.GONE : View.VISIBLE);
        }
        if (btnEditProfile != null) {
            btnEditProfile.setVisibility(enable ? View.GONE : View.VISIBLE);
        }
    }

    private void setupListeners() {
        btnEditProfile.setOnClickListener(v -> {
            populateData();
            setEditMode(true);
            Toast.makeText(requireContext(), "Edit mode enabled", Toast.LENGTH_SHORT).show();
        });

        btnCancelEdit.setOnClickListener(v -> {
            populateData();
            setEditMode(false);
            Toast.makeText(requireContext(), "Edits cancelled", Toast.LENGTH_SHORT).show();
        });

        btnSaveProfile.setOnClickListener(v -> {
            String name = etEditName.getText() != null ? etEditName.getText().toString().trim() : "";
            String phone = etEditPhone.getText() != null ? etEditPhone.getText().toString().trim() : "";
            String company = etEditCompany.getText() != null ? etEditCompany.getText().toString().trim() : "";
            String address = etEditAddress.getText() != null ? etEditAddress.getText().toString().trim() : "";

            if (name.isEmpty()) {
                etEditName.setError("Name cannot be empty");
                return;
            }

            SessionManager session = SessionManager.getInstance(requireContext());
            session.updateEmployerProfile(name, phone, company, address);

            populateData();
            setEditMode(false);
            Toast.makeText(requireContext(), "Employer profile updated successfully!", Toast.LENGTH_SHORT).show();
        });

        btnLogout.setOnClickListener(v -> {
            SessionManager.getInstance(requireContext()).logout();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
