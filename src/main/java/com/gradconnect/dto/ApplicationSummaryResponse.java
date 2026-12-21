package com.gradconnect.dto;

import com.gradconnect.entity.ApplicationStatus;

import java.time.LocalDateTime;

public record ApplicationSummaryResponse(
        Long id,
        Long jobId,
        String jobTitle,
        String company,
        ApplicationStatus status,
        LocalDateTime appliedAt,
        LocalDateTime updatedAt
) { }