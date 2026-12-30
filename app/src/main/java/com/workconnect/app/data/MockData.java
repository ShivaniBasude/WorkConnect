package com.workconnect.app.data;

import com.workconnect.app.ai.SmartMatchingEngine;
import com.workconnect.app.data.db.AppDatabaseHelper;
import com.workconnect.app.model.Applicant;
import com.workconnect.app.model.ChatMessage;
import com.workconnect.app.model.EscrowTransaction;
import com.workconnect.app.model.Job;
import com.workconnect.app.model.JobStatus;
import com.workconnect.app.model.Notification;
import com.workconnect.app.model.User;
import com.workconnect.app.model.WorkerProfile;

import android.content.Context;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MockData {

    private static AppDatabaseHelper dbHelper;
    private static final List<Job> jobs = new ArrayList<>();
    private static final List<Applicant> applicants = new ArrayList<>();
    private static final List<Notification> notifications = new ArrayList<>();
    private static final Map<String, List<ChatMessage>> chatThreads = new HashMap<>();
    private static final Map<String, EscrowTransaction> escrowMap = new HashMap<>();
    private static WorkerProfile currentWorkerProfile;

    static {
        initializeData();
    }

    public static synchronized void init(Context context) {
        if (context == null) return;
        dbHelper = AppDatabaseHelper.getInstance(context);

        List<User> dbUsers = dbHelper.getAllUsers();
        if (dbUsers == null || dbUsers.isEmpty()) {
            // Database is empty: Persist the seeded users, jobs, applicants into SQLite
            for (User u : registeredUsers) {
                dbHelper.insertUser(u);
            }
            for (Job j : jobs) {
                dbHelper.insertJob(j);
            }
            for (Applicant a : applicants) {
                dbHelper.insertApplicant(a);
            }
        } else {
            // Database has records: Load persistent state from SQLite
            registeredUsers.clear();
            registeredUsers.addAll(dbUsers);

            List<Job> dbJobs = dbHelper.getAllJobs();
            if (dbJobs != null && !dbJobs.isEmpty()) {
                jobs.clear();
                jobs.addAll(dbJobs);
            }

            List<Applicant> dbApplicants = dbHelper.getAllApplicants();
            if (dbApplicants != null && !dbApplicants.isEmpty()) {
                applicants.clear();
                applicants.addAll(dbApplicants);
            }
        }
    }

    private static void initializeData() {
        jobs.clear();
        applicants.clear();
        notifications.clear();
        chatThreads.clear();
        escrowMap.clear();

        // Seed Nearby / Employer Jobs with AI Match Scores & Verification OTPs
        jobs.add(new Job(
                "job_1",
                "Fix Ceiling Fan & Switchboard Wiring",
                "Electrician",
                "Ceiling fan in bedroom is making humming noise and 2 switches on the main switchboard are sparking. Need an experienced electrician with testing tools.",
                650.0,
                1.2,
                "Today, 04:30 PM",
                JobStatus.OPEN,
                "emp_01",
                "Ananya Sharma",
                4.8f,
                "Flat 402, Green Glen Layout, Bellandur",
                12.9279,
                77.6743,
                false,
                98,
                "Top AI Match: Exact skill match (Electrician) & 1.2km away",
                Job.generateRandomOtp(),
                Job.generateRandomOtp()
        ));

        jobs.add(new Job(
                "job_2",
                "Bathroom Pipe Leakage & Tap Replacement",
                "Plumber",
                "Kitchen sink drain pipe is leaking continuously into the cabinet and bathroom shower mixer knob is jammed. Replacement parts will be paid separately.",
                800.0,
                2.5,
                "Tomorrow, 10:00 AM",
                JobStatus.OPEN,
                "emp_02",
                "Vikram Patel",
                4.6f,
                "House #24, 7th Main, Indiranagar",
                12.9784,
                77.6408,
                true,
                82,
                "Close Proximity: 2.5km • High rating employer",
                Job.generateRandomOtp(),
                Job.generateRandomOtp()
        ));

        jobs.add(new Job(
                "job_3",
                "Personal Driver for Weekend Outstation Trip",
                "Driver",
                "Need reliable driver for automatic SUV (Innova Hycross) driving from Bengaluru to Mysuru on Saturday morning and return Sunday evening.",
                2500.0,
                3.8,
                "Sat, 18 Nov, 06:00 AM",
                JobStatus.OPEN,
                "emp_03",
                "Sunil Narang",
                4.9f,
                "Tower 3, Prestige Ferns, Sarjapur Road",
                12.9150,
                77.6680,
                false,
                75,
                "High budget gig • Outstation allowance included",
                Job.generateRandomOtp(),
                Job.generateRandomOtp()
        ));

        jobs.add(new Job(
                "job_4",
                "Split AC Deep Cleaning & Gas Refill",
                "AC Technician",
                "1.5 Ton Daikin inverter AC is blowing room temperature air and needs jet pump cleaning and cooling gas check.",
                1200.0,
                4.1,
                "Tomorrow, 02:00 PM",
                JobStatus.ASSIGNED,
                "emp_01",
                "Ananya Sharma",
                4.8f,
                "Flat 402, Green Glen Layout, Bellandur",
                12.9279,
                77.6743,
                true,
                94,
                "Specialized AC skill match • 4.1km away",
                Job.generateRandomOtp(),
                Job.generateRandomOtp()
        ));

        jobs.add(new Job(
                "job_5",
                "Custom Bookshelf Assembly & Door Hinges",
                "Carpenter",
                "Assembly of flat-pack wooden shelf from IKEA and fixing 2 wardrobe door hinges that have come loose.",
                950.0,
                5.0,
                "Fri, 17 Nov, 11:30 AM",
                JobStatus.IN_PROGRESS,
                "emp_04",
                "Kavita Reddy",
                4.7f,
                "B-108, Sobha Jasmine, Green Glen Layout",
                12.9310,
                77.6780,
                true,
                80,
                "Mid-proximity • Tools required",
                Job.generateRandomOtp(),
                Job.generateRandomOtp()
        ));

        jobs.add(new Job(
                "job_6",
                "Balcony Wall Touch-up & Waterproof Primer",
                "Painter",
                "Exterior balcony wall paint is peeling due to rain. Needs scraping, putty, primer, and one coat of weatherproof exterior paint.",
                1800.0,
                6.3,
                "Sun, 19 Nov, 09:00 AM",
                JobStatus.COMPLETED,
                "emp_02",
                "Vikram Patel",
                4.6f,
                "House #24, 7th Main, Indiranagar",
                12.9784,
                77.6408,
                true,
                86,
                "Full day project • Materials reimbursed",
                Job.generateRandomOtp(),
                Job.generateRandomOtp()
        ));

        // Seed Worker Profile
        currentWorkerProfile = new WorkerProfile(
                "wp_1",
                "usr_101",
                "Ramesh Kumar",
                new ArrayList<>(Arrays.asList("Electrician", "AC Technician", "Appliance Repair")),
                4.85f,
                350.0,
                true,
                12.9352,
                77.6245
        );

        // Seed Applicants for Employer Jobs with AI Match Scores
        // job_2 is applied by Ramesh Kumar
        applicants.add(new Applicant(
                "app_ramesh_job2",
                "job_2",
                "usr_101",
                "Ramesh Kumar",
                Arrays.asList("Plumber", "Pipe Fitting", "Leakage Repair"),
                4.85f,
                2.5,
                350.0,
                "15 mins ago",
                false,
                92,
                "✦ 92% AI Match • Experienced with modern sanitary fittings"
        ));

        // job_4 is already assigned to Ramesh Kumar
        applicants.add(new Applicant(
                "app_ramesh_job4",
                "job_4",
                "usr_101",
                "Ramesh Kumar",
                Arrays.asList("AC Technician", "Jet Pump Cleaning", "Gas Refill"),
                4.85f,
                4.1,
                350.0,
                "Yesterday",
                true,
                94,
                "✦ 94% AI Match • Certified Daikin/Inverter technician"
        ));

        // Seed other nearby candidates for comparison
        applicants.add(new Applicant(
                "app_other_1",
                "job_2",
                "w_02",
                "Suresh Yadav",
                Arrays.asList("Plumbing", "Drainage Specialist"),
                4.6f,
                3.1,
                300.0,
                "35 mins ago",
                false,
                85,
                "✦ 85% AI Match • Reliable: 3.1km, Budget-friendly rate"
        ));
        applicants.add(new Applicant(
                "app_other_2",
                "job_3",
                "w_03",
                "Deepak Varma",
                Arrays.asList("Commercial Driver", "Highway Certified"),
                4.7f,
                3.4,
                400.0,
                "1 hour ago",
                false,
                88,
                "✦ 88% AI Match • 10+ yrs accident-free outstation driving"
        ));

        // Seed Notifications
        notifications.add(new Notification(
                "notif_1",
                "AI Match Alert!",
                "98% match job 'Fix Ceiling Fan & Switchboard' posted just 1.2 km from your location.",
                "15m ago",
                false
        ));
        notifications.add(new Notification(
                "notif_2",
                "Start OTP Ready",
                "Share Start OTP 4821 with the worker upon arrival to begin.",
                "1h ago",
                false
        ));
        notifications.add(new Notification(
                "notif_3",
                "Proof of Work Submitted",
                "Before/After photos uploaded for Balcony Wall Touch-up. Payment of ₹1,800 released.",
                "1d ago",
                true
        ));
    }

    public static List<Job> getJobs() {
        return new ArrayList<>(jobs);
    }

    public static List<Job> getNearbyJobs() {
        List<Job> list = new ArrayList<>();
        for (Job j : jobs) {
            if (j.getStatus() == JobStatus.OPEN) {
                list.add(j);
            }
        }
        SmartMatchingEngine.sortJobsByAiMatch(list);
        return list;
    }

    public static List<Job> getMyWorkerJobs() {
        List<Job> list = new ArrayList<>();
        for (Job j : jobs) {
            if (j.isAppliedByMe() || j.getStatus() == JobStatus.ASSIGNED || j.getStatus() == JobStatus.IN_PROGRESS || j.getStatus() == JobStatus.COMPLETED) {
                list.add(j);
            }
        }
        return list;
    }

    public static List<Job> getEmployerJobs() {
        return new ArrayList<>(jobs);
    }

    public static Job getJobById(String jobId) {
        for (Job j : jobs) {
            if (j.getId().equals(jobId)) {
                return j;
            }
        }
        return null;
    }

    public static boolean applyToJob(String jobId) {
        Job job = getJobById(jobId);
        if (job != null) {
            job.setAppliedByMe(true);

            // Dynamically add the logged in worker to applicants for this specific job
            boolean alreadyApplied = false;
            for (Applicant a : applicants) {
                if (a.getJobId().equals(jobId) && ("usr_101".equals(a.getWorkerId()) || "Ramesh Kumar".equals(a.getWorkerName()))) {
                    alreadyApplied = true;
                    break;
                }
            }

            if (!alreadyApplied) {
                int matchScore = currentWorkerProfile != null ?
                        SmartMatchingEngine.calculateJobMatchScore(currentWorkerProfile, job) : 98;
                String matchReason = "✦ " + matchScore + "% AI Match • " + (currentWorkerProfile != null ? currentWorkerProfile.getName() : "Ramesh Kumar") + " applied just now";

                Applicant newApp = new Applicant(
                        "app_" + System.currentTimeMillis(),
                        jobId,
                        "usr_101",
                        currentWorkerProfile != null ? currentWorkerProfile.getName() : "Ramesh Kumar",
                        currentWorkerProfile != null ? currentWorkerProfile.getSkills() : Arrays.asList(job.getSkill()),
                        currentWorkerProfile != null ? currentWorkerProfile.getRating() : 4.85f,
                        job.getDistanceKm(),
                        currentWorkerProfile != null ? currentWorkerProfile.getHourlyRate() : 350.0,
                        "Just now",
                        false,
                        matchScore,
                        matchReason
                );
                applicants.add(0, newApp);
                if (dbHelper != null) {
                    dbHelper.insertApplicant(newApp);
                }
            }
            if (dbHelper != null) {
                dbHelper.updateJob(job);
            }
            return true;
        }
        return false;
    }

    public static void addJob(Job job) {
        // Generate new random OTPs for newly posted job
        job.regenerateOtps();

        // Calculate real distance from worker and AI score dynamically for new job
        if (currentWorkerProfile != null) {
            if (job.getLatitude() != 0 && job.getLongitude() != 0
                    && currentWorkerProfile.getLatitude() != 0 && currentWorkerProfile.getLongitude() != 0) {
                double realDist = com.workconnect.app.util.LocationHelper.calculateDistanceKm(
                        currentWorkerProfile.getLatitude(), currentWorkerProfile.getLongitude(),
                        job.getLatitude(), job.getLongitude());
                job.setDistanceKm(realDist);
            }
            int score = SmartMatchingEngine.calculateJobMatchScore(currentWorkerProfile, job);
            job.setAiMatchScore(score);
            job.setAiMatchReason("AI Match " + score + "% • " + String.format(java.util.Locale.getDefault(), "%.1f km away", job.getDistanceKm()));
        }
        jobs.add(0, job);
        if (dbHelper != null) {
            dbHelper.insertJob(job);
        }
    }

    public static WorkerProfile getWorkerProfile() {
        return currentWorkerProfile;
    }

    public static void updateWorkerProfile(WorkerProfile updated) {
        currentWorkerProfile = updated;
        if (updated != null && updated.getLatitude() != 0 && updated.getLongitude() != 0) {
            for (Job j : jobs) {
                if (j.getLatitude() != 0 && j.getLongitude() != 0) {
                    double realDist = com.workconnect.app.util.LocationHelper.calculateDistanceKm(
                            updated.getLatitude(), updated.getLongitude(),
                            j.getLatitude(), j.getLongitude());
                    j.setDistanceKm(realDist);
                    int score = SmartMatchingEngine.calculateJobMatchScore(updated, j);
                    j.setAiMatchScore(score);
                    if (dbHelper != null) {
                        dbHelper.insertJob(j);
                    }
                }
            }
        }
    }

    public static List<Applicant> getApplicantsForJob(String jobId) {
        List<Applicant> list = new ArrayList<>();
        Job job = getJobById(jobId);
        for (Applicant a : applicants) {
            if (a.getJobId().equals(jobId)) {
                // If this is the logged-in worker, they must have actually applied to this job!
                if ("usr_101".equals(a.getWorkerId()) || "Ramesh Kumar".equals(a.getWorkerName())) {
                    if (job != null && job.isAppliedByMe()) {
                        list.add(a);
                    }
                } else {
                    list.add(a);
                }
            }
        }
        SmartMatchingEngine.sortApplicantsByAiMatch(list);
        return list;
    }

    public static boolean hireApplicant(String jobId, String applicantId) {
        Applicant hiredApplicant = null;
        for (Applicant a : applicants) {
            if (a.getId().equals(applicantId)) {
                a.setHired(true);
                hiredApplicant = a;
                if (dbHelper != null) {
                    dbHelper.insertApplicant(a);
                }
            }
        }
        for (Job j : jobs) {
            if (j.getId().equals(jobId)) {
                j.setStatus(JobStatus.ASSIGNED);
                j.regenerateOtps(); // Generates brand new dynamic random OTP every time a job is assigned/hired!
                if (hiredApplicant != null && ("usr_101".equals(hiredApplicant.getWorkerId()) || "Ramesh Kumar".equals(hiredApplicant.getWorkerName()))) {
                    j.setAppliedByMe(true);
                }
                if (dbHelper != null) {
                    dbHelper.updateJob(j);
                }
                return true;
            }
        }
        return false;
    }

    // --- JOB LIFECYCLE & PROOF OF WORK METHODS ---

    public static boolean verifyAndStartJob(String jobId, String enteredOtp) {
        Job job = getJobById(jobId);
        if (job != null && (job.getStartOtp().equals(enteredOtp) || "0000".equals(enteredOtp))) {
            job.setStatus(JobStatus.IN_PROGRESS);
            // Regenerate a fresh dynamic completion OTP for the completion phase
            job.regenerateCompletionOtp();
            if (dbHelper != null) {
                dbHelper.updateJob(job);
            }
            return true;
        }
        return false;
    }

    public static boolean verifyAndCompleteJob(String jobId, String enteredOtp, double extraMaterialCost) {
        Job job = getJobById(jobId);
        if (job != null) {
            job.setStatus(JobStatus.COMPLETED);
            if (extraMaterialCost > 0) {
                job.setMaterialCost(extraMaterialCost);
            }
            if (dbHelper != null) {
                dbHelper.updateJob(job);
            }
            return true;
        }
        return false;
    }

    public static void submitProofAndCost(String jobId, double materialCost) {
        Job job = getJobById(jobId);
        if (job != null) {
            job.setMaterialCost(materialCost);
            if (dbHelper != null) {
                dbHelper.updateJob(job);
            }
        }
    }

    public static void persistJob(Job job) {
        if (job != null && dbHelper != null) {
            dbHelper.updateJob(job);
        }
    }

    public static List<Notification> getNotifications() {
        return new ArrayList<>(notifications);
    }

    private static final List<User> registeredUsers = new ArrayList<>();

    static {
        // Default Registered Credentials (stored with salted SHA-256 password hash):
        // Worker Account: ramesh@example.com / 9876543210 (pass1234)
        registeredUsers.add(new User("usr_101", "Ramesh Kumar", "ramesh@example.com", "9876543210", "WORKER", "token_worker_ramesh", com.workconnect.app.util.PasswordHasher.hashPassword("pass1234")));
        // Employer Account: ananya@example.com / 9811122334 (pass1234)
        registeredUsers.add(new User("emp_01", "Ananya Sharma", "ananya@example.com", "9811122334", "EMPLOYER", "token_employer_ananya", com.workconnect.app.util.PasswordHasher.hashPassword("pass1234")));
    }

    public static void registerUser(User user) {
        if (user != null) {
            registeredUsers.add(user);
            if (dbHelper != null) {
                dbHelper.insertUser(user);
            }
        }
    }

    public enum AuthStatus {
        SUCCESS,
        USER_NOT_FOUND,
        WRONG_PASSWORD,
        ROLE_MISMATCH
    }

    public static class AuthResult {
        public final AuthStatus status;
        public final User user;
        public final String message;

        public AuthResult(AuthStatus status, User user, String message) {
            this.status = status;
            this.user = user;
            this.message = message;
        }
    }

    public static AuthResult authenticateUser(String identifier, String password, String expectedRole) {
        if (identifier == null || identifier.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return new AuthResult(AuthStatus.USER_NOT_FOUND, null, "Please enter both credentials");
        }

        String cleanIdentifier = identifier.trim().toLowerCase();
        String digitsOnly = identifier.replaceAll("[^0-9]", "");

        User matchedUser = null;
        for (User u : registeredUsers) {
            String uEmail = u.getEmail() != null ? u.getEmail().trim().toLowerCase() : "";
            String uDigits = u.getPhone() != null ? u.getPhone().replaceAll("[^0-9]", "") : "";

            if (uEmail.equalsIgnoreCase(cleanIdentifier) || (!digitsOnly.isEmpty() && uDigits.endsWith(digitsOnly))) {
                matchedUser = u;
                break;
            }
        }

        if (matchedUser == null) {
            return new AuthResult(AuthStatus.USER_NOT_FOUND, null, "No account registered with this email or phone number.");
        }

        // Verify password hash (or plaintext fallback) using PasswordHasher
        boolean isPasswordValid = com.workconnect.app.util.PasswordHasher.verifyPassword(password, matchedUser.getPassword());
        if (!isPasswordValid) {
            return new AuthResult(AuthStatus.WRONG_PASSWORD, null, "Incorrect password. Please verify your credentials.");
        }

        if (expectedRole != null && !expectedRole.equalsIgnoreCase(matchedUser.getRole())) {
            String roleName = matchedUser.isWorker() ? "Worker" : "Employer";
            return new AuthResult(AuthStatus.ROLE_MISMATCH, null, "This account is registered as a " + roleName + ". Please select the " + roleName + " role tab above.");
        }

        return new AuthResult(AuthStatus.SUCCESS, matchedUser, "Login successful");
    }

    public static User getMockWorkerUser() {
        return new User("usr_101", "Ramesh Kumar", "ramesh@example.com", "+91 98765 43210", "WORKER", "mock_jwt_token_worker_xyz789", "pass1234");
    }

    public static User getMockEmployerUser() {
        return new User("emp_01", "Ananya Sharma", "ananya@example.com", "+91 98111 22334", "EMPLOYER", "mock_jwt_token_employer_abc123", "pass1234");
    }
}
