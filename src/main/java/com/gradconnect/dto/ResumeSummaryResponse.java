package com.gradconnect.dto;

import com.gradconnect.entity.ResumeStatus;

import java.time.LocalDateTime;

public record ResumeSummaryResponse(
        Long id,
        String fileName,
        long fileSizeBytes,
        int pageCount,
        ResumeStatus status,
        int textLength,
        LocalDateTime createdAt
) { }