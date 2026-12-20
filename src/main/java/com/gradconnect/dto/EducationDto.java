package com.gradconnect.dto;

import jakarta.validation.constraints.*;

public record EducationDto(
        @NotBlank(message = "Institution is required") @Size(max = 150) String institution,
        @NotBlank(message = "Degree is required") @Size(max = 100) String degree,
        @Size(max = 100) String fieldOfStudy,
        @Min(value = 1950, message = "Start year is invalid") @Max(value = 2100, message = "Start year is invalid") Integer startYear,
        @Min(value = 1950, message = "End year is invalid") @Max(value = 2100, message = "End year is invalid") Integer endYear,
        @Size(max = 50) String grade
) { }