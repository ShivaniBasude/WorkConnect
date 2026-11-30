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

    private static final int SPLASH_DELAY_MS = 1600;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        animateViews();

        new Handler(Looper.getMainLooper()).postDelayed(this::checkSessionAndNavigate, SPLASH_DELAY_MS);
    }

    private void animateViews() {
        android.view.View cardLogo = findViewById(R.id.card_splash_logo);
        android.view.View tvTitle = findViewById(R.id.tv_splash_title);
        android.view.View tvTagline = findViewById(R.id.tv_splash_tagline);
        android.view.View layoutBadges = findViewById(R.id.layout_splash_badges);

        if (cardLogo != null) {
            cardLogo.setScaleX(0.6f);
            cardLogo.setScaleY(0.6f);
            cardLogo.setAlpha(0f);
            cardLogo.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .alpha(1.0f)
                    .setDuration(750)
                    .setInterpolator(new android.view.animation.OvershootInterpolator(1.2f))
                    .start();
        }

        if (tvTitle != null) {
            tvTitle.setTranslationY(30f);
            tvTitle.setAlpha(0f);
            tvTitle.animate()
                    .translationY(0f)
                    .alpha(1.0f)
                    .setStartDelay(200)
                    .setDuration(600)
                    .start();
        }

        if (tvTagline != null) {
            tvTagline.setAlpha(0f);
            tvTagline.animate()
                    .alpha(1.0f)
                    .setStartDelay(400)
                    .setDuration(500)
                    .start();
        }

        if (layoutBadges != null) {
            layoutBadges.setAlpha(0f);
            layoutBadges.setTranslationY(20f);
            layoutBadges.animate()
                    .alpha(1.0f)
                    .translationY(0f)
                    .setStartDelay(500)
                    .setDuration(600)
                    .start();
        }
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
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
