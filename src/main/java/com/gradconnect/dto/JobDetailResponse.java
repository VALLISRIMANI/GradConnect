package com.gradconnect.dto;

import com.gradconnect.entity.JobType;

import java.time.LocalDateTime;
import java.util.List;

public record JobDetailResponse(
        Long id,
        String title,
        String company,
        String location,
        JobType jobType,
        Integer minExperienceYears,
        String description,
        String eligibility,
        String applyUrl,
        boolean active,
        LocalDateTime createdAt,
        List<String> requiredSkills,
        List<String> preferredSkills,
        Integer matchScore             // null for admin views
) { }