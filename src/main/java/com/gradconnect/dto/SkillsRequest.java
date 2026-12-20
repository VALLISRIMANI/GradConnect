package com.gradconnect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record SkillsRequest(
        @NotNull(message = "skills list is required")
        @Size(max = 60, message = "At most 60 skills")
        List<@NotBlank(message = "Skill name cannot be blank") @Size(max = 50, message = "Skill name must be at most 50 characters") String> skills
) { }