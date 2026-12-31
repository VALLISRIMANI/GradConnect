package com.gradconnect.dto;

import com.gradconnect.ai.ExtractedResume;
import com.gradconnect.entity.ResumeStatus;

import java.time.LocalDateTime;

public record ResumeDetailResponse(
        Long id,
        String fileName,
        long fileSizeBytes,
        int pageCount,
        ResumeStatus status,
        int textLength,
        String textPreview,
        ExtractedResume extracted,      // null until AI extraction succeeds
        String warning,                 // set when the upload worked but the AI step did not
        LocalDateTime createdAt
) { }