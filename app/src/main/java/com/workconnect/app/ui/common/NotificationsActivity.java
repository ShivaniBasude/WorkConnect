package com.workconnect.app.ui.common;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.workconnect.app.R;
import com.workconnect.app.model.Notification;
import com.workconnect.app.viewmodel.JobViewModel;

import java.util.List;

public class NotificationsActivity extends AppCompatActivity {

    private MaterialToolbar toolbar;
    private RecyclerView rvNotifications;
    private View layoutEmpty;
    private NotificationAdapter adapter;
    private JobViewModel jobViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        toolbar = findViewById(R.id.toolbar_notifications);
        rvNotifications = findViewById(R.id.rv_notifications);
        layoutEmpty = findViewById(R.id.layout_notif_empty);

        toolbar.setNavigationOnClickListener(v -> finish());

        adapter = new NotificationAdapter();
        rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        rvNotifications.setAdapter(adapter);

        jobViewModel = new ViewModelProvider(this).get(JobViewModel.class);
        jobViewModel.getNotifications().observe(this, this::updateNotifications);

        jobViewModel.loadNotifications();
    }

    private void updateNotifications(List<Notification> list) {
        adapter.setNotifications(list);
        boolean empty = list == null || list.isEmpty();
        layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvNotifications.setVisibility(empty ? View.GONE : View.VISIBLE);
    }
}
