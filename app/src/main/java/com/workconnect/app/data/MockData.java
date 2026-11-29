package com.workconnect.app.data;

import com.workconnect.app.model.Applicant;
import com.workconnect.app.model.Job;
import com.workconnect.app.model.JobStatus;
import com.workconnect.app.model.Notification;
import com.workconnect.app.model.User;
import com.workconnect.app.model.WorkerProfile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MockData {

    private static final List<Job> jobs = new ArrayList<>();
    private static final List<Applicant> applicants = new ArrayList<>();
    private static final List<Notification> notifications = new ArrayList<>();
    private static WorkerProfile currentWorkerProfile;

    static {
        initializeData();
    }

    private static void initializeData() {
        jobs.clear();
        applicants.clear();
        notifications.clear();

        // Seed Nearby / Employer Jobs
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
                false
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
                false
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
                false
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
                true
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
                false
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
                true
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

        // Seed Applicants for Employer Jobs
        applicants.add(new Applicant(
                "app_1",
                "job_1",
                "w_01",
                "Ramesh Kumar",
                Arrays.asList("Electrician", "Wiring", "Safety Certified"),
                4.9f,
                1.2,
                350.0,
                "10 mins ago",
                false
        ));
        applicants.add(new Applicant(
                "app_2",
                "job_1",
                "w_02",
                "Suresh Yadav",
                Arrays.asList("Electrician", "Generator Tech"),
                4.6f,
                2.8,
                300.0,
                "25 mins ago",
                false
        ));
        applicants.add(new Applicant(
                "app_3",
                "job_1",
                "w_03",
                "Deepak Varma",
                Arrays.asList("Electrician", "Solar Technician"),
                4.7f,
                3.4,
                400.0,
                "1 hour ago",
                false
        ));

        // Seed Notifications
        notifications.add(new Notification(
                "notif_1",
                "New Job Alert Nearby!",
                "A new Electrician job 'Fix Ceiling Fan & Switchboard Wiring' was posted 1.2 km away.",
                "15m ago",
                false
        ));
        notifications.add(new Notification(
                "notif_2",
                "Application Update",
                "Employer Ananya Sharma reviewed your profile for Split AC Cleaning.",
                "2h ago",
                false
        ));
        notifications.add(new Notification(
                "notif_3",
                "Payment Received",
                "₹1,800 received for Balcony Wall Touch-up & Waterproof Primer.",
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
        // Return jobs posted by current employer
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
        for (Job j : jobs) {
            if (j.getId().equals(jobId)) {
                j.setAppliedByMe(true);
                return true;
            }
        }
        return false;
    }

    public static void addJob(Job job) {
        jobs.add(0, job);
    }

    public static WorkerProfile getWorkerProfile() {
        return currentWorkerProfile;
    }

    public static void updateWorkerProfile(WorkerProfile updated) {
        currentWorkerProfile = updated;
    }

    public static List<Applicant> getApplicantsForJob(String jobId) {
        return new ArrayList<>(applicants);
    }

    public static List<Notification> getNotifications() {
        return new ArrayList<>(notifications);
    }

    public static User getMockWorkerUser() {
        return new User("usr_101", "Ramesh Kumar", "ramesh@example.com", "+91 98765 43210", "WORKER", "mock_jwt_token_worker_xyz789");
    }

    public static User getMockEmployerUser() {
        return new User("emp_01", "Ananya Sharma", "ananya@example.com", "+91 98111 22334", "EMPLOYER", "mock_jwt_token_employer_abc123");
    }
}
