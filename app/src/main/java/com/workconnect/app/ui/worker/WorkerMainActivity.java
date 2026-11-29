package com.workconnect.app.ui.worker;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.workconnect.app.R;
import com.workconnect.app.ui.common.NotificationsActivity;

public class WorkerMainActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private ImageButton btnNotifications;
    private BottomNavigationView bottomNav;

    private final Fragment nearbyJobsFragment = new NearbyJobsFragment();
    private final Fragment myJobsFragment = new MyJobsFragment();
    private final Fragment workerProfileFragment = new WorkerProfileFragment();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_worker_main);

        initViews();
        setupNavigation();

        if (savedInstanceState == null) {
            loadFragment(nearbyJobsFragment, "Nearby Jobs");
        }
    }

    private void initViews() {
        toolbar = findViewById(R.id.worker_toolbar);
        btnNotifications = findViewById(R.id.btn_notifications);
        bottomNav = findViewById(R.id.worker_bottom_nav);

        btnNotifications.setOnClickListener(v -> {
            startActivity(new Intent(this, NotificationsActivity.class));
        });
    }

    private void setupNavigation() {
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_worker_jobs) {
                loadFragment(nearbyJobsFragment, "Nearby Jobs");
                return true;
            } else if (itemId == R.id.nav_worker_my_jobs) {
                loadFragment(myJobsFragment, "My Jobs");
                return true;
            } else if (itemId == R.id.nav_worker_profile) {
                loadFragment(workerProfileFragment, "My Profile");
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment, String title) {
        toolbar.setTitle(title);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.worker_fragment_container, fragment)
                .commit();
    }
}
