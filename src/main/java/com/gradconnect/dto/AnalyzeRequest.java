package com.gradconnect.dto;

import jakarta.validation.constraints.Size;

public record AnalyzeRequest(
        @Size(max = 100, message = "Target role must be at most 100 characters") String targetRole
) { }