package com.workconnect.app.network;

import com.workconnect.app.model.Applicant;
import com.workconnect.app.model.Job;
import com.workconnect.app.model.Notification;
import com.workconnect.app.model.User;
import com.workconnect.app.model.WorkerProfile;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Retrofit API interface skeleton for future Spring Boot REST endpoints.
 * Replace mock calls with these once backend is connected.
 */
public interface ApiService {

    // --- AUTH ENDPOINTS ---
    // TODO: Spring Boot AuthController endpoints (@PostMapping("/api/auth/login"))
    @POST("api/auth/login")
    Call<User> login(@Body Object loginRequest);

    // TODO: Spring Boot AuthController endpoints (@PostMapping("/api/auth/register"))
    @POST("api/auth/register")
    Call<User> register(@Body Object registerRequest);

    // --- JOBS ENDPOINTS ---
    // TODO: Spring Boot JobController (@GetMapping("/api/jobs/nearby"))
    @GET("api/jobs/nearby")
    Call<List<Job>> getNearbyJobs(
            @Query("lat") double lat,
            @Query("lng") double lng,
            @Query("radiusKm") double radiusKm,
            @Query("skill") String skill
    );

    // TODO: Spring Boot JobController (@GetMapping("/api/jobs/my"))
    @GET("api/jobs/my")
    Call<List<Job>> getMyJobs();

    // TODO: Spring Boot JobController (@GetMapping("/api/jobs/{id}"))
    @GET("api/jobs/{id}")
    Call<Job> getJobDetails(@Path("id") String jobId);

    // TODO: Spring Boot JobController (@PostMapping("/api/jobs"))
    @POST("api/jobs")
    Call<Job> postJob(@Body Job job);

    // TODO: Spring Boot JobController (@PostMapping("/api/jobs/{id}/apply"))
    @POST("api/jobs/{id}/apply")
    Call<Void> applyToJob(@Path("id") String jobId);

    // --- APPLICANTS & HIRING ---
    // TODO: Spring Boot JobController (@GetMapping("/api/jobs/{id}/applicants"))
    @GET("api/jobs/{id}/applicants")
    Call<List<Applicant>> getApplicants(@Path("id") String jobId);

    // TODO: Spring Boot JobController (@POST("/api/jobs/{id}/hire/{workerId}"))
    @POST("api/jobs/{jobId}/hire/{workerId}")
    Call<Void> hireWorker(@Path("jobId") String jobId, @Path("workerId") String workerId);

    // --- PROFILE ENDPOINTS ---
    // TODO: Spring Boot ProfileController (@GetMapping("/api/profiles/worker/{userId}"))
    @GET("api/profiles/worker/{userId}")
    Call<WorkerProfile> getWorkerProfile(@Path("userId") String userId);

    // TODO: Spring Boot ProfileController (@PUT("/api/profiles/worker/{userId}"))
    @PUT("api/profiles/worker/{userId}")
    Call<WorkerProfile> updateWorkerProfile(@Path("userId") String userId, @Body WorkerProfile profile);

    // --- LIFECYCLE & VERIFICATION ENDPOINTS ---
    // TODO: Spring Boot JobLifecycleController (@PostMapping("/api/jobs/{id}/start-otp"))
    @POST("api/jobs/{id}/start-otp")
    Call<Void> verifyStartOtp(@Path("id") String jobId, @Query("otp") String otp);

    // TODO: Spring Boot JobLifecycleController (@PostMapping("/api/jobs/{id}/complete-otp"))
    @POST("api/jobs/{id}/complete-otp")
    Call<Void> verifyCompleteOtp(@Path("id") String jobId, @Query("otp") String otp, @Query("materialCost") double materialCost);

    // --- AI & SMART MATCHING ENDPOINTS ---
    // TODO: Spring Boot AiMatchingController (@GetMapping("/api/ai/recommend-jobs"))
    @GET("api/ai/recommend-jobs")
    Call<List<Job>> getAiRecommendedJobs(@Query("workerId") String workerId);

    // TODO: Spring Boot AiMatchingController (@GetMapping("/api/ai/recommend-applicants"))
    @GET("api/ai/recommend-applicants/{jobId}")
    Call<List<Applicant>> getAiRankedApplicants(@Path("jobId") String jobId);

    // --- NOTIFICATIONS ---
    // TODO: Spring Boot NotificationController (@GetMapping("/api/notifications"))
    @GET("api/notifications")
    Call<List<Notification>> getNotifications();
}
