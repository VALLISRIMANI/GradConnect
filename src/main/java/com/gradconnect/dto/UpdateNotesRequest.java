package com.gradconnect.dto;

import jakarta.validation.constraints.Size;

public record UpdateNotesRequest(
        @Size(max = 2000, message = "Notes must be at most 2000 characters") String notes
) { }