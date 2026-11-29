package com.workconnect.app.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Applicant implements Serializable {
    private String id;
    private String jobId;
    private String workerId;
    private String workerName;
    private List<String> skills;
    private float rating;
    private double distanceKm;
    private double hourlyRate;
    private String appliedDate;
    private boolean isHired;

    public Applicant() {
        this.skills = new ArrayList<>();
    }

    public Applicant(String id, String jobId, String workerId, String workerName,
                     List<String> skills, float rating, double distanceKm,
                     double hourlyRate, String appliedDate, boolean isHired) {
        this.id = id;
        this.jobId = jobId;
        this.workerId = workerId;
        this.workerName = workerName;
        this.skills = skills != null ? skills : new ArrayList<>();
        this.rating = rating;
        this.distanceKm = distanceKm;
        this.hourlyRate = hourlyRate;
        this.appliedDate = appliedDate;
        this.isHired = isHired;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getJobId() { return jobId; }
    public void setJobId(String jobId) { this.jobId = jobId; }

    public String getWorkerId() { return workerId; }
    public void setWorkerId(String workerId) { this.workerId = workerId; }

    public String getWorkerName() { return workerName; }
    public void setWorkerName(String workerName) { this.workerName = workerName; }

    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }

    public double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }

    public String getAppliedDate() { return appliedDate; }
    public void setAppliedDate(String appliedDate) { this.appliedDate = appliedDate; }

    public boolean isHired() { return isHired; }
    public void setHired(boolean hired) { isHired = hired; }
}
