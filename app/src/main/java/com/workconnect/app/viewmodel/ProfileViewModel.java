package com.workconnect.app.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.workconnect.app.data.MockData;
import com.workconnect.app.model.WorkerProfile;

public class ProfileViewModel extends ViewModel {

    private final MutableLiveData<WorkerProfile> workerProfile = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isSaving = new MutableLiveData<>(false);
    private final MutableLiveData<String> saveMessage = new MutableLiveData<>();

    public LiveData<WorkerProfile> getWorkerProfile() { return workerProfile; }
    public LiveData<Boolean> getIsSaving() { return isSaving; }
    public LiveData<String> getSaveMessage() { return saveMessage; }

    public void loadProfile() {
        // TODO: Replace with ApiClient.getApiService(context).getWorkerProfile(userId)
        workerProfile.setValue(MockData.getWorkerProfile());
    }

    public void updateProfile(WorkerProfile profile) {
        isSaving.setValue(true);
        // TODO: Replace with ApiClient.getApiService(context).updateWorkerProfile(userId, profile)
        MockData.updateWorkerProfile(profile);
        workerProfile.setValue(profile);
        isSaving.setValue(false);
        saveMessage.setValue("Profile updated successfully!");
    }
}
