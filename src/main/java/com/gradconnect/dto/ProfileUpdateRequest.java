package com.gradconnect.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProfileUpdateRequest(
        @Size(max = 150, message = "Headline must be at most 150 characters") String headline,
        @Size(max = 2000, message = "Summary must be at most 2000 characters") String summary,
        @Size(max = 100, message = "Location must be at most 100 characters") String location,
        @Size(max = 100, message = "Target role must be at most 100 characters") String targetRole,
        @Size(max = 255) @Pattern(regexp = ValidationRules.HTTP_URL, message = "LinkedIn URL must start with http:// or https://") String linkedinUrl,
        @Size(max = 255) @Pattern(regexp = ValidationRules.HTTP_URL, message = "GitHub URL must start with http:// or https://") String githubUrl,
        @Size(max = 500, message = "Career interests must be at most 500 characters") String careerInterests
) { }