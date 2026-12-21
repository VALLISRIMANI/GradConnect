package com.gradconnect.dto;

import com.gradconnect.entity.ApplicationStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record UserDashboardResponse(
        long jobsViewed,
        long jobsSaved,
        long totalApplications,
        long interviews,
        long offers,
        Map<String, Long> applicationsByStatus,
        List<RecentActivity> recentActivity,
        List<TopMatch> topMatches,
        List<MissingSkill> topMissingSkills
) {
    public record RecentActivity(Long applicationId, String jobTitle, String company,
                                 ApplicationStatus fromStatus, ApplicationStatus toStatus,
                                 LocalDateTime changedAt) { }

    public record TopMatch(Long jobId, String title, String company, int matchScore) { }

    /** A required skill you lack, and how many active jobs ask for it. */
    public record MissingSkill(String skill, long jobCount) { }
}