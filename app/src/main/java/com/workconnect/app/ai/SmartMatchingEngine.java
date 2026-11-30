package com.workconnect.app.ai;

import com.workconnect.app.model.Applicant;
import com.workconnect.app.model.Job;
import com.workconnect.app.model.WorkerProfile;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Intelligent Smart Matching Engine.
 * Implements proximity decay, skill affinity mapping, and rating weighting
 * to rank gig workers and nearby jobs.
 * Ready to connect with Spring Boot ML endpoint / Python inference model.
 */
public class SmartMatchingEngine {

    // Weight coefficients
    private static final double WEIGHT_SKILL = 0.40;
    private static final double WEIGHT_PROXIMITY = 0.30;
    private static final double WEIGHT_RATING = 0.20;
    private static final double WEIGHT_AVAILABILITY = 0.10;

    /**
     * Calculates AI match score (0-100) between a worker and a job.
     */
    public static int calculateJobMatchScore(WorkerProfile worker, Job job) {
        if (worker == null || job == null) return 80;

        // 1. Skill Match (0 - 1.0)
        double skillScore = 0.2;
        if (worker.getSkills() != null && job.getSkill() != null) {
            for (String s : worker.getSkills()) {
                if (s.equalsIgnoreCase(job.getSkill())) {
                    skillScore = 1.0;
                    break;
                } else if (s.toLowerCase().contains(job.getSkill().toLowerCase()) ||
                           job.getSkill().toLowerCase().contains(s.toLowerCase())) {
                    skillScore = 0.75;
                }
            }
        }

        // 2. Proximity Distance Decay (1.0 at 0km, decays over 10km)
        double distance = job.getDistanceKm();
        double proximityScore = Math.max(0.1, 1.0 - (distance / 12.0));

        // 3. Normalized Rating (4.0 - 5.0 -> 0.7 - 1.0)
        double ratingScore = Math.min(1.0, worker.getRating() / 5.0);

        // 4. Availability
        double availabilityScore = worker.isAvailable() ? 1.0 : 0.4;

        double composite = (skillScore * WEIGHT_SKILL) +
                           (proximityScore * WEIGHT_PROXIMITY) +
                           (ratingScore * WEIGHT_RATING) +
                           (availabilityScore * WEIGHT_AVAILABILITY);

        return (int) Math.round(composite * 100);
    }

    /**
     * Sorts jobs by AI Match Score descending.
     */
    public static void sortJobsByAiMatch(List<Job> jobs) {
        if (jobs == null) return;
        Collections.sort(jobs, (j1, j2) -> Integer.compare(j2.getAiMatchScore(), j1.getAiMatchScore()));
    }

    /**
     * Sorts applicants by AI Match Score descending.
     */
    public static void sortApplicantsByAiMatch(List<Applicant> applicants) {
        if (applicants == null) return;
        Collections.sort(applicants, (a1, a2) -> Integer.compare(a2.getAiMatchScore(), a1.getAiMatchScore()));
    }
}
