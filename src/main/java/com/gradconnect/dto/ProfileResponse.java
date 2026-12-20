package com.gradconnect.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ProfileResponse(
        String fullName,
        String email,
        String headline,
        String summary,
        String location,
        String targetRole,
        String linkedinUrl,
        String githubUrl,
        String careerInterests,
        List<EducationDto> educations,
        List<ProjectDto> projects,
        List<CertificationDto> certifications,
        List<String> skills,
        LocalDateTime updatedAt
) { }