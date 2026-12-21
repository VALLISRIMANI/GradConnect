package com.gradconnect.dto;

import com.gradconnect.entity.ApplicationStatus;

import java.time.LocalDateTime;
import java.util.List;

public record ApplicationDetailResponse(
        Long id,
        Long jobId,
        String jobTitle,
        String company,
        String location,
        ApplicationStatus status,
        String notes,
        LocalDateTime appliedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<ApplicationStatus> allowedNextStatuses,
        List<HistoryEntryResponse> history
) { }