package com.gradconnect.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ProjectsRequest(
        @NotNull(message = "projects list is required")
        @Size(max = 30, message = "At most 30 projects")
        List<@Valid ProjectDto> projects
) { }