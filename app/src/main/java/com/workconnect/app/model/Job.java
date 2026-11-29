package com.workconnect.app.model;

import java.io.Serializable;

public class Job implements Serializable {
    private String id;
    private String title;
    private String skill;
    private String description;
    private double budget;
    private double distanceKm;
    private String scheduledDateTime;
    private JobStatus status;
    private String employerId;
    private String employerName;
    private float employerRating;
    private String address;
    private double latitude;
    private double longitude;
    private boolean isAppliedByMe;

    public Job() {
        this.status = JobStatus.OPEN;
    }

    public Job(String id, String title, String skill, String description, double budget,
               double distanceKm, String scheduledDateTime, JobStatus status,
               String employerId, String employerName, float employerRating,
               String address, double latitude, double longitude, boolean isAppliedByMe) {
        this.id = id;
        this.title = title;
        this.skill = skill;
        this.description = description;
        this.budget = budget;
        this.distanceKm = distanceKm;
        this.scheduledDateTime = scheduledDateTime;
        this.status = status;
        this.employerId = employerId;
        this.employerName = employerName;
        this.employerRating = employerRating;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.isAppliedByMe = isAppliedByMe;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSkill() { return skill; }
    public void setSkill(String skill) { this.skill = skill; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getBudget() { return budget; }
    public void setBudget(double budget) { this.budget = budget; }

    public double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }

    public String getScheduledDateTime() { return scheduledDateTime; }
    public void setScheduledDateTime(String scheduledDateTime) { this.scheduledDateTime = scheduledDateTime; }

    public JobStatus getStatus() { return status; }
    public void setStatus(JobStatus status) { this.status = status; }

    public String getEmployerId() { return employerId; }
    public void setEmployerId(String employerId) { this.employerId = employerId; }

    public String getEmployerName() { return employerName; }
    public void setEmployerName(String employerName) { this.employerName = employerName; }

    public float getEmployerRating() { return employerRating; }
    public void setEmployerRating(float employerRating) { this.employerRating = employerRating; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public boolean isAppliedByMe() { return isAppliedByMe; }
    public void setAppliedByMe(boolean appliedByMe) { isAppliedByMe = appliedByMe; }
}
