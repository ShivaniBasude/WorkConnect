package com.workconnect.app;

import android.app.Application;

import com.workconnect.app.data.MockData;

public class WorkConnectApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize SQLite Database and load persistent data
        MockData.init(this);
    }
}
