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
import com.workconnect.app.model.WorkerProfile;
import com.workconnect.app.ui.employer.EmployerMainActivity;
import com.workconnect.app.ui.worker.WorkerMainActivity;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilPhone, tilEmail, tilPassword;
    private TextInputEditText etName, etPhone, etEmail, etPassword;
    private RadioGroup rgRole;
    private RadioButton rbWorker, rbEmployer;
    private MaterialButton btnRegister;
    private TextView tvLinkLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initViews();
        setupListeners();
    }

    private void initViews() {
        tilName = findViewById(R.id.til_register_name);
        tilPhone = findViewById(R.id.til_register_phone);
        tilEmail = findViewById(R.id.til_register_email);
        tilPassword = findViewById(R.id.til_register_password);

        etName = findViewById(R.id.et_register_name);
        etPhone = findViewById(R.id.et_register_phone);
        etEmail = findViewById(R.id.et_register_email);
        etPassword = findViewById(R.id.et_register_password);

        rgRole = findViewById(R.id.rg_register_role);
        rbWorker = findViewById(R.id.rb_register_worker);
        rbEmployer = findViewById(R.id.rb_register_employer);

        btnRegister = findViewById(R.id.btn_register);
        tvLinkLogin = findViewById(R.id.tv_link_login);
    }

    private void setupListeners() {
        btnRegister.setOnClickListener(v -> {
            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String phone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

            if (name.isEmpty()) {
                tilName.setError("Name is required");
                return;
            } else {
                tilName.setError(null);
            }

            if (phone.isEmpty()) {
                tilPhone.setError("Phone number is required");
                return;
            } else {
                tilPhone.setError(null);
            }

            if (email.isEmpty()) {
                tilEmail.setError("Email is required");
                return;
            } else {
                tilEmail.setError(null);
            }

            if (password.length() < 6) {
                tilPassword.setError("Password must be at least 6 characters");
                return;
            } else {
                tilPassword.setError(null);
            }

            String selectedRole = rbEmployer.isChecked() ? "EMPLOYER" : "WORKER";

            // TODO: Call ApiClient.getApiService(this).register(...)
            String fakeToken = "mock_token_" + System.currentTimeMillis();
            String fakeUserId = "usr_" + System.currentTimeMillis();

            // Register in MockData credentials registry with hashed password
            String hashedPassword = com.workconnect.app.util.PasswordHasher.hashPassword(password);
            User newUser = new User(fakeUserId, name, email, phone, selectedRole, fakeToken, hashedPassword);
            MockData.registerUser(newUser);

            // If registered as worker, also initialize their WorkerProfile
            if ("WORKER".equalsIgnoreCase(selectedRole)) {
                MockData.updateWorkerProfile(new WorkerProfile(
                        "wp_" + System.currentTimeMillis(),
                        fakeUserId,
                        name,
                        new java.util.ArrayList<>(java.util.Arrays.asList("Electrician", "Plumber")),
                        5.0f,
                        350.0,
                        true,
                        12.9352,
                        77.6245
                ));
            }

            // Persist session
            SessionManager.getInstance(this).createLoginSession(
                    fakeToken,
                    selectedRole,
                    fakeUserId,
                    name,
                    email,
                    phone
            );

            Toast.makeText(this, "Account created as " + selectedRole, Toast.LENGTH_SHORT).show();

            Intent intent;
            if ("EMPLOYER".equalsIgnoreCase(selectedRole)) {
                intent = new Intent(this, EmployerMainActivity.class);
            } else {
                intent = new Intent(this, WorkerMainActivity.class);
            }
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        tvLinkLogin.setOnClickListener(v -> finish());
    }
}
