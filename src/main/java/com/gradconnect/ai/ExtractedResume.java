package com.gradconnect.ai;

import java.util.List;

/** Sanitized, structured resume data. Every field here has been checked by our own code. */
public record ExtractedResume(
        String summary,
        List<String> skills,
        List<Education> education,
        List<Experience> experience,
        List<Project> projects,
        List<Certification> certifications
) {
    public record Education(String institution, String degree, String fieldOfStudy,
                            Integer startYear, Integer endYear, String grade) { }

    public record Experience(String company, String role, String startDate, String endDate,
                             String description) { }

    public record Project(String title, String description, String techStack, String url) { }

    public record Certification(String name, String issuer, Integer year) { }
}