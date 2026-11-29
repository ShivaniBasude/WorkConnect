package com.workconnect.app.ui.employer;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.workconnect.app.R;
import com.workconnect.app.ui.common.NotificationsActivity;

public class EmployerMainActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private ImageButton btnNotifications;
    private BottomNavigationView bottomNav;

    private final Fragment employerJobsFragment = new EmployerJobsFragment();
    private final Fragment postJobFragment = new PostJobFragment();
    private final Fragment employerProfileFragment = new EmployerProfileFragment();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employer_main);

        initViews();
        setupNavigation();

        if (savedInstanceState == null) {
            loadFragment(employerJobsFragment, "My Posted Jobs");
        }
    }

    private void initViews() {
        toolbar = findViewById(R.id.employer_toolbar);
        btnNotifications = findViewById(R.id.btn_employer_notifications);
        bottomNav = findViewById(R.id.employer_bottom_nav);

        btnNotifications.setOnClickListener(v -> {
            startActivity(new Intent(this, NotificationsActivity.class));
        });
    }

    private void setupNavigation() {
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_employer_my_jobs) {
                loadFragment(employerJobsFragment, "My Posted Jobs");
                return true;
            } else if (itemId == R.id.nav_employer_post_job) {
                loadFragment(postJobFragment, "Post a New Job");
                return true;
            } else if (itemId == R.id.nav_employer_profile) {
                loadFragment(employerProfileFragment, "Employer Profile");
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment, String title) {
        toolbar.setTitle(title);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.employer_fragment_container, fragment)
                .commit();
    }
}
