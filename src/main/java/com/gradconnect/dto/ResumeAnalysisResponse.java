package com.gradconnect.dto;

import com.gradconnect.ai.AnalysisResult;

import java.time.LocalDateTime;
import java.util.List;

public record ResumeAnalysisResponse(
        Long id,
        Long resumeId,
        String targetRole,
        AnalysisResult feedback,
        List<CheckItem> basicChecks,
        LocalDateTime createdAt
) { }