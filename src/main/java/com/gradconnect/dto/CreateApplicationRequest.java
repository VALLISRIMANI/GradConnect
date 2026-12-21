package com.gradconnect.dto;

import com.gradconnect.entity.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateApplicationRequest(
        @NotNull(message = "jobId is required") Long jobId,
        ApplicationStatus status,                       // optional: SAVED (default) or APPLIED
        @Size(max = 2000, message = "Notes must be at most 2000 characters") String notes
) { }