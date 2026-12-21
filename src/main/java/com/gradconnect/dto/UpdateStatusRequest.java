package com.gradconnect.dto;

import com.gradconnect.entity.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateStatusRequest(
        @NotNull(message = "status is required") ApplicationStatus status,
        @Size(max = 500, message = "Note must be at most 500 characters") String note
) { }