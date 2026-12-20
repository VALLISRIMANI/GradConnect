package com.gradconnect.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record EducationsRequest(
        @NotNull(message = "educations list is required")
        @Size(max = 20, message = "At most 20 education entries")
        List<@Valid EducationDto> educations
) { }