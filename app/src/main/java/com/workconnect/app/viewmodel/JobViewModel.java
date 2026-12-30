package com.workconnect.app.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.workconnect.app.data.MockData;
import com.workconnect.app.model.Applicant;
import com.workconnect.app.model.Job;
import com.workconnect.app.model.JobStatus;
import com.workconnect.app.model.Notification;

import java.util.List;

public class JobViewModel extends ViewModel {

    private final MutableLiveData<List<Job>> nearbyJobs = new MutableLiveData<>();
    private final MutableLiveData<List<Job>> myJobs = new MutableLiveData<>();
    private final MutableLiveData<Job> currentJob = new MutableLiveData<>();
    private final MutableLiveData<List<Applicant>> applicants = new MutableLiveData<>();
    private final MutableLiveData<List<Notification>> notifications = new MutableLiveData<>();

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> actionMessage = new MutableLiveData<>();

    public LiveData<List<Job>> getNearbyJobs() { return nearbyJobs; }
    public LiveData<List<Job>> getMyJobs() { return myJobs; }
    public LiveData<Job> getCurrentJob() { return currentJob; }
    public LiveData<List<Applicant>> getApplicants() { return applicants; }
    public LiveData<List<Notification>> getNotifications() { return notifications; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getActionMessage() { return actionMessage; }

    public void loadNearbyJobs() {
        isLoading.setValue(true);
        // TODO: Replace with ApiClient.getApiService(context).getNearbyJobs(...)
        nearbyJobs.setValue(MockData.getNearbyJobs());
        isLoading.setValue(false);
    }

    public void filterNearbyJobs(String query) {
        if (query == null || query.trim().isEmpty()) {
            nearbyJobs.setValue(MockData.getNearbyJobs());
            return;
        }
        String lower = query.toLowerCase().trim();
        List<Job> all = MockData.getNearbyJobs();
        List<Job> filtered = new java.util.ArrayList<>();
        for (Job j : all) {
            if (j.getTitle().toLowerCase().contains(lower) || j.getSkill().toLowerCase().contains(lower)) {
                filtered.add(j);
            }
        }
        nearbyJobs.setValue(filtered);
    }

    public void loadMyWorkerJobs() {
        isLoading.setValue(true);
        // TODO: Replace with ApiClient.getApiService(context).getMyJobs()
        myJobs.setValue(MockData.getMyWorkerJobs());
        isLoading.setValue(false);
    }

    private String currentEmployerFilterId = null;

    public void setEmployerFilterId(String employerId) {
        this.currentEmployerFilterId = employerId;
    }

    public void loadEmployerJobs() {
        loadEmployerJobs(currentEmployerFilterId);
    }

    // Load jobs posted by the currently logged‑in employer (if employerId provided), otherwise all jobs
    public void loadEmployerJobs(String employerId) {
        this.currentEmployerFilterId = employerId;
        isLoading.setValue(true);
        // TODO: Replace with ApiClient.getApiService(context).getEmployerJobs()
        List<Job> all = MockData.getEmployerJobs();
        if (employerId != null && !employerId.trim().isEmpty()) {
            List<Job> filtered = new java.util.ArrayList<>();
            for (Job j : all) {
                if (employerId.equalsIgnoreCase(j.getEmployerId())) {
                    filtered.add(j);
                }
            }
            myJobs.setValue(filtered);
        } else {
            myJobs.setValue(all);
        }
        isLoading.setValue(false);
    }

    public void loadJobDetails(String jobId) {
        isLoading.setValue(true);
        // TODO: Replace with ApiClient.getApiService(context).getJobDetails(jobId)
        Job job = MockData.getJobById(jobId);
        currentJob.setValue(job);
        isLoading.setValue(false);
    }

    public void applyToJob(String jobId) {
        isLoading.setValue(true);
        // Simulate quick network delay
        boolean success = MockData.applyToJob(jobId);
        if (success) {
            Job updated = MockData.getJobById(jobId);
            currentJob.setValue(updated);
            actionMessage.setValue("Applied successfully!");
            loadNearbyJobs();
            loadMyWorkerJobs();
        }
        isLoading.setValue(false);
    }

    public void postJob(Job job) {
        isLoading.setValue(true);
        // TODO: Replace with ApiClient.getApiService(context).postJob(job)
        MockData.addJob(job);
        actionMessage.setValue("Job posted successfully!");
        isLoading.setValue(false);
    }

    public void loadApplicants(String jobId) {
        isLoading.setValue(true);
        // TODO: Replace with ApiClient.getApiService(context).getApplicants(jobId)
        applicants.setValue(MockData.getApplicantsForJob(jobId));
        isLoading.setValue(false);
    }

    public void hireApplicant(String jobId, String applicantId) {
        isLoading.setValue(true);
        boolean success = MockData.hireApplicant(jobId, applicantId);
        if (success) {
            actionMessage.setValue("Worker hired successfully!");
            loadApplicants(jobId);
            loadJobDetails(jobId);
            loadEmployerJobs();
        }
        isLoading.setValue(false);
    }

    public boolean verifyAndStartJob(String jobId, String otp) {
        boolean success = MockData.verifyAndStartJob(jobId, otp);
        if (success) {
            actionMessage.setValue("Start OTP verified! Job status is now IN_PROGRESS.");
            loadJobDetails(jobId);
            loadMyWorkerJobs();
            return true;
        } else {
            actionMessage.setValue("Invalid Start OTP. Please ask employer for the 4-digit code.");
            return false;
        }
    }

    public void submitProofAndCost(String jobId, double materialCost) {
        Job job = MockData.getJobById(jobId);
        if (job != null) {
            MockData.submitProofAndCost(jobId, materialCost);
            actionMessage.setValue("Completion & extra material cost submitted! Waiting for employer approval.");
            loadJobDetails(jobId);
            loadMyWorkerJobs();
        }
    }

    public boolean verifyAndCompleteJob(String jobId, String otp, double materialCost) {
        boolean success = MockData.verifyAndCompleteJob(jobId, otp, materialCost);
        if (success) {
            actionMessage.setValue("Work approved & verified! Payment has been released.");
            loadJobDetails(jobId);
            loadMyWorkerJobs();
            loadEmployerJobs();
            return true;
        } else {
            actionMessage.setValue("Could not complete job.");
            return false;
        }
    }

    public void loadNotifications() {
        isLoading.setValue(true);
        // TODO: Replace with ApiClient.getApiService(context).getNotifications()
        notifications.setValue(MockData.getNotifications());
        isLoading.setValue(false);
    }
}
