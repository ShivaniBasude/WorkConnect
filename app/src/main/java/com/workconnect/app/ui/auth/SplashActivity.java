package com.workconnect.app.ui.auth;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.workconnect.app.R;
import com.workconnect.app.data.SessionManager;
import com.workconnect.app.ui.employer.EmployerMainActivity;
import com.workconnect.app.ui.worker.WorkerMainActivity;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY_MS = 1400;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(this::checkSessionAndNavigate, SPLASH_DELAY_MS);
    }

    private void checkSessionAndNavigate() {
        SessionManager session = SessionManager.getInstance(this);
        Intent intent;

        if (session.isLoggedIn()) {
            if ("EMPLOYER".equalsIgnoreCase(session.getRole())) {
                intent = new Intent(this, EmployerMainActivity.class);
            } else {
                intent = new Intent(this, WorkerMainActivity.class);
            }
        } else {
            intent = new Intent(this, LoginActivity.class);
        }

        startActivity(intent);
        finish();
    }
}
