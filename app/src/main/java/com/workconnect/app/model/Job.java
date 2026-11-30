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

    // AI & Smart Matching fields
    private int aiMatchScore; // e.g. 98%
    private String aiMatchReason;

    // Job Lifecycle & Proof of Work fields
    private String startOtp; // 4-digit OTP provided by employer on arrival
    private String completionOtp; // 4-digit OTP provided upon inspection
    private boolean isBeforePhotoUploaded;
    private boolean isAfterPhotoUploaded;
    private double materialCost;

    public static String generateRandomOtp() {
        return String.valueOf(1000 + new java.util.Random().nextInt(9000));
    }

    public Job() {
        this.status = JobStatus.OPEN;
        this.aiMatchScore = 90;
        this.startOtp = generateRandomOtp();
        this.completionOtp = generateRandomOtp();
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
        this.aiMatchScore = 92;
        this.aiMatchReason = "High demand skill in your area";
        this.startOtp = generateRandomOtp();
        this.completionOtp = generateRandomOtp();
        this.isBeforePhotoUploaded = false;
        this.isAfterPhotoUploaded = false;
        this.materialCost = 0.0;
    }

    public Job(String id, String title, String skill, String description, double budget,
               double distanceKm, String scheduledDateTime, JobStatus status,
               String employerId, String employerName, float employerRating,
               String address, double latitude, double longitude, boolean isAppliedByMe,
               int aiMatchScore, String aiMatchReason, String startOtp, String completionOtp) {
        this(id, title, skill, description, budget, distanceKm, scheduledDateTime, status,
             employerId, employerName, employerRating, address, latitude, longitude, isAppliedByMe);
        this.aiMatchScore = aiMatchScore;
        this.aiMatchReason = aiMatchReason;
        this.startOtp = startOtp != null ? startOtp : generateRandomOtp();
        this.completionOtp = completionOtp != null ? completionOtp : generateRandomOtp();
    }

    public void regenerateOtps() {
        this.startOtp = generateRandomOtp();
        this.completionOtp = generateRandomOtp();
    }

    public void regenerateCompletionOtp() {
        this.completionOtp = generateRandomOtp();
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

    public int getAiMatchScore() { return aiMatchScore; }
    public void setAiMatchScore(int aiMatchScore) { this.aiMatchScore = aiMatchScore; }

    public String getAiMatchReason() { return aiMatchReason; }
    public void setAiMatchReason(String aiMatchReason) { this.aiMatchReason = aiMatchReason; }

    public String getStartOtp() { return startOtp != null ? startOtp : "4821"; }
    public void setStartOtp(String startOtp) { this.startOtp = startOtp; }

    public String getCompletionOtp() { return completionOtp != null ? completionOtp : "7395"; }
    public void setCompletionOtp(String completionOtp) { this.completionOtp = completionOtp; }

    public boolean isBeforePhotoUploaded() { return isBeforePhotoUploaded; }
    public void setBeforePhotoUploaded(boolean beforePhotoUploaded) { isBeforePhotoUploaded = beforePhotoUploaded; }

    public boolean isAfterPhotoUploaded() { return isAfterPhotoUploaded; }
    public void setAfterPhotoUploaded(boolean afterPhotoUploaded) { isAfterPhotoUploaded = afterPhotoUploaded; }

    public double getMaterialCost() { return materialCost; }
    public void setMaterialCost(double materialCost) { this.materialCost = materialCost; }

    public double getTotalAmount() {
        return budget + materialCost;
    }

    public String getEscrowBadgeText() {
        if (status == JobStatus.COMPLETED) {
            return "💸 Escrow Released (₹" + String.format(java.util.Locale.getDefault(), "%.0f", getTotalAmount()) + ")";
        } else if (status == JobStatus.ASSIGNED || status == JobStatus.IN_PROGRESS) {
            return "🛡️ Escrow Secured (₹" + String.format(java.util.Locale.getDefault(), "%.0f", getTotalAmount()) + ")";
        } else {
            return "🛡️ Escrow Protected";
        }
    }
}
