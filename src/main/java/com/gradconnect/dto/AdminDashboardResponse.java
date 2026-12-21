package com.gradconnect.dto;

import java.util.Map;

public record AdminDashboardResponse(
        long totalUsers,
        long newUsersLast7Days,
        long activeUsersLast30Days,
        long totalJobs,
        long activeJobs,
        long totalApplications,
        Map<String, Long> applicationsByStatus
) { }