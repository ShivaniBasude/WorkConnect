package com.workconnect.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.workconnect.app.R;
import com.workconnect.app.data.MockData;
import com.workconnect.app.data.SessionManager;
import com.workconnect.app.model.User;
import com.workconnect.app.ui.employer.EmployerMainActivity;
import com.workconnect.app.ui.worker.WorkerMainActivity;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilIdentifier, tilPassword;
    private TextInputEditText etIdentifier, etPassword;
    private RadioGroup rgRole;
    private RadioButton rbWorker, rbEmployer;
    private MaterialButton btnSignIn, btnQuickWorker, btnQuickEmployer;
    private TextView tvLinkRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initViews();
        setupListeners();
    }

    private void initViews() {
        tilIdentifier = findViewById(R.id.til_login_identifier);
        tilPassword = findViewById(R.id.til_login_password);
        etIdentifier = findViewById(R.id.et_login_identifier);
        etPassword = findViewById(R.id.et_login_password);
        rgRole = findViewById(R.id.rg_login_role);
        rbWorker = findViewById(R.id.rb_login_worker);
        rbEmployer = findViewById(R.id.rb_login_employer);
        btnSignIn = findViewById(R.id.btn_sign_in);
        btnQuickWorker = findViewById(R.id.btn_quick_worker);
        btnQuickEmployer = findViewById(R.id.btn_quick_employer);
        tvLinkRegister = findViewById(R.id.tv_link_register);
    }

    private void setupListeners() {
        // Quick worker login
        btnQuickWorker.setOnClickListener(v -> {
            etIdentifier.setText("ramesh@example.com");
            etPassword.setText("pass1234");
            rbWorker.setChecked(true);
            performLogin("WORKER");
        });

        // Quick employer login
        btnQuickEmployer.setOnClickListener(v -> {
            etIdentifier.setText("ananya@example.com");
            etPassword.setText("pass1234");
            rbEmployer.setChecked(true);
            performLogin("EMPLOYER");
        });

        // Sign In button
        btnSignIn.setOnClickListener(v -> {
            String identifier = etIdentifier.getText() != null ? etIdentifier.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

            if (identifier.isEmpty()) {
                tilIdentifier.setError("Please enter your email or phone");
                return;
            } else {
                tilIdentifier.setError(null);
            }

            if (password.isEmpty()) {
                tilPassword.setError("Please enter your password");
                return;
            } else {
                tilPassword.setError(null);
            }

            String selectedRole = rbEmployer.isChecked() ? "EMPLOYER" : "WORKER";
            performLogin(selectedRole);
        });

        // Register link
        tvLinkRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }

    private void performLogin(String role) {
        // TODO: Replace with Retrofit call: ApiClient.getApiService(this).login(...)
        User user = "EMPLOYER".equalsIgnoreCase(role)
                ? MockData.getMockEmployerUser()
                : MockData.getMockWorkerUser();

        // Save session in SharedPreferences
        SessionManager.getInstance(this).createLoginSession(
                user.getToken(),
                user.getRole(),
                user.getId(),
                user.getName(),
                user.getEmail()
        );

        Toast.makeText(this, "Welcome " + user.getName() + " (" + user.getRole() + ")", Toast.LENGTH_SHORT).show();

        Intent intent;
        if (user.isEmployer()) {
            intent = new Intent(this, EmployerMainActivity.class);
        } else {
            intent = new Intent(this, WorkerMainActivity.class);
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
