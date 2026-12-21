package com.gradconnect.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record UsageDashboardResponse(
        int days,
        long activeUsers,
        List<DailyCount> dailyActiveUsers,
        Map<String, Long> eventsByType,
        List<JobViews> topViewedJobs
) {
    public record DailyCount(LocalDate date, long users) { }

    public record JobViews(Long jobId, String title, String company, long views) { }
}