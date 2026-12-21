package com.gradconnect.dto;

import com.gradconnect.entity.JobType;
import jakarta.validation.constraints.*;

import java.util.List;

public record JobRequest(
        @NotBlank(message = "Title is required") @Size(max = 150) String title,
        @NotBlank(message = "Company is required") @Size(max = 150) String company,
        @Size(max = 100) String location,
        @NotNull(message = "Job type is required (FULL_TIME, PART_TIME, INTERNSHIP, CONTRACT)") JobType jobType,
        @Min(value = 0, message = "Experience cannot be negative") @Max(value = 40, message = "Experience is too high") Integer minExperienceYears,
        @NotBlank(message = "Description is required") @Size(max = 5000) String description,
        @Size(max = 1000) String eligibility,
        @Size(max = 255) @Pattern(regexp = ValidationRules.HTTP_URL, message = "Apply URL must start with http:// or https://") String applyUrl,
        @Size(max = 30, message = "At most 30 required skills")
        List<@NotBlank(message = "Skill name cannot be blank") @Size(max = 50) String> requiredSkills,
        @Size(max = 30, message = "At most 30 preferred skills")
        List<@NotBlank(message = "Skill name cannot be blank") @Size(max = 50) String> preferredSkills
) { }