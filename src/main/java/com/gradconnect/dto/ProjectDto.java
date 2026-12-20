package com.gradconnect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProjectDto(
        @NotBlank(message = "Project title is required") @Size(max = 150) String title,
        @Size(max = 2000) String description,
        @Size(max = 300) String techStack,
        @Size(max = 255) @Pattern(regexp = ValidationRules.HTTP_URL, message = "Project URL must start with http:// or https://") String url
) { }