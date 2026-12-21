package com.gradconnect.dto;

import com.gradconnect.entity.ApplicationStatus;

import java.time.LocalDateTime;

public record HistoryEntryResponse(
        ApplicationStatus fromStatus,
        ApplicationStatus toStatus,
        String note,
        LocalDateTime changedAt
) { }