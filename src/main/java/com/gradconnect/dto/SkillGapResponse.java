package com.gradconnect.dto;

import java.util.List;

public record SkillGapResponse(
        Long jobId,
        String jobTitle,
        String company,
        int matchScore,
        String readiness,
        Integer minExperienceYears,
        List<String> matchedRequiredSkills,
        List<String> missingRequiredSkills,
        List<String> matchedPreferredSkills,
        List<String> missingPreferredSkills,
        List<String> suggestions,
        String summary
) { }