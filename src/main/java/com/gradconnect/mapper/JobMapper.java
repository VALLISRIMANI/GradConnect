package com.gradconnect.mapper;

import com.gradconnect.dto.JobDetailResponse;
import com.gradconnect.dto.JobSummaryResponse;
import com.gradconnect.entity.Job;
import com.gradconnect.entity.JobSkill;

import java.util.List;

public final class JobMapper {

    private JobMapper() { }

    public static JobSummaryResponse toSummary(Job j, Integer matchScore, Integer missingRequiredCount) {
        return new JobSummaryResponse(j.getId(), j.getTitle(), j.getCompany(), j.getLocation(),
                j.getJobType(), j.getMinExperienceYears(), j.isActive(), j.getCreatedAt(),
                matchScore, missingRequiredCount);
    }

    public static JobDetailResponse toDetail(Job j, List<JobSkill> skills, Integer matchScore) {
        return new JobDetailResponse(j.getId(), j.getTitle(), j.getCompany(), j.getLocation(),
                j.getJobType(), j.getMinExperienceYears(), j.getDescription(), j.getEligibility(),
                j.getApplyUrl(), j.isActive(), j.getCreatedAt(),
                names(skills, true), names(skills, false), matchScore);
    }

    private static List<String> names(List<JobSkill> skills, boolean required) {
        return skills.stream()
                .filter(js -> js.isRequired() == required)
                .map(js -> js.getSkill().getName())
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }
}