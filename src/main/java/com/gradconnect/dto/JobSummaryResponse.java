package com.gradconnect.dto;

import com.gradconnect.entity.JobType;

import java.time.LocalDateTime;

public record JobSummaryResponse(
        Long id,
        String title,
        String company,
        String location,
        JobType jobType,
        Integer minExperienceYears,
        boolean active,
        LocalDateTime createdAt,
        Integer matchScore,            // null for admin views
        Integer missingRequiredCount   // null for admin views
) { }