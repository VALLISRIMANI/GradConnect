package com.gradconnect.dto;

import jakarta.validation.constraints.*;

public record CertificationDto(
        @NotBlank(message = "Certification name is required") @Size(max = 150) String name,
        @Size(max = 100) String issuer,
        @Min(value = 1950, message = "Issue year is invalid") @Max(value = 2100, message = "Issue year is invalid") Integer issueYear
) { }