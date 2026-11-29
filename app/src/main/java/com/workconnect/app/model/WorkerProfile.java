package com.workconnect.app.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class WorkerProfile implements Serializable {
    private String id;
    private String userId;
    private String name;
    private List<String> skills;
    private float rating;
    private double hourlyRate;
    private boolean isAvailable;
    private double latitude;
    private double longitude;

    public WorkerProfile() {
        this.skills = new ArrayList<>();
    }

    public WorkerProfile(String id, String userId, String name, List<String> skills,
                         float rating, double hourlyRate, boolean isAvailable,
                         double latitude, double longitude) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.skills = skills != null ? skills : new ArrayList<>();
        this.rating = rating;
        this.hourlyRate = hourlyRate;
        this.isAvailable = isAvailable;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
}
