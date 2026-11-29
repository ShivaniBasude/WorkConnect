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

import com.google.android.material.button.MaterialButton;
import com.workconnect.app.R;
import com.workconnect.app.data.SessionManager;
import com.workconnect.app.ui.auth.LoginActivity;

public class EmployerProfileFragment extends Fragment {

    private TextView tvName, tvPhone, tvEmail;
    private MaterialButton btnLogout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_employer_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvName = view.findViewById(R.id.tv_employer_profile_name);
        tvPhone = view.findViewById(R.id.tv_employer_profile_phone);
        tvEmail = view.findViewById(R.id.tv_employer_profile_email);
        btnLogout = view.findViewById(R.id.btn_employer_logout);

        SessionManager session = SessionManager.getInstance(requireContext());
        tvName.setText(session.getUserName());
        tvEmail.setText(session.getUserEmail());
        tvPhone.setText("+91 98111 22334");

        btnLogout.setOnClickListener(v -> {
            session.logout();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
