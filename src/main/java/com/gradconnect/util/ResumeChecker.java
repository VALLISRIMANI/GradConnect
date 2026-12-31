package com.gradconnect.util;

import com.gradconnect.dto.CheckItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Rule-based checks. No AI: free, instant and easy to explain. */
public final class ResumeChecker {

    private ResumeChecker() { }

    private static final Pattern IMPACT = Pattern.compile(
            "\\b\\d+(?:\\.\\d+)?\\s?(?:%|x\\b|\\+|k\\b|ms\\b|users|requests|students|customers|records)",
            Pattern.CASE_INSENSITIVE);

    public static List<CheckItem> run(String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        int words = text.isBlank() ? 0 : text.trim().split("\\s+").length;

        List<CheckItem> checks = new ArrayList<>();
        checks.add(new CheckItem("Email address present", TextRedactor.EMAIL.matcher(text).find(),
                "Add a professional email address at the top."));
        checks.add(new CheckItem("Phone number present", TextRedactor.PHONE.matcher(text).find(),
                "Add a phone number recruiters can call."));
        checks.add(new CheckItem("GitHub or LinkedIn link",
                lower.contains("github.com") || lower.contains("linkedin.com"),
                "Link your GitHub and LinkedIn profiles."));
        checks.add(new CheckItem("Reasonable length (150 to 900 words)", words >= 150 && words <= 900,
                "Aim for one page. Fresher resumes are rarely longer than two."));
        checks.add(new CheckItem("Education section", lower.contains("education"),
                "Add an Education section with degree, college and years."));
        checks.add(new CheckItem("Skills section", lower.contains("skills"),
                "Add a Skills section listing your technologies."));
        checks.add(new CheckItem("Projects section", lower.contains("project"),
                "Add 2 to 3 projects with the tech stack used."));
        checks.add(new CheckItem("Experience or internship",
                lower.contains("experience") || lower.contains("internship"),
                "Add internships, training or freelance work if you have any."));
        checks.add(new CheckItem("Measurable results (numbers, %)", countMatches(IMPACT, text) >= 2,
                "Add numbers: users served, speed-ups, percentages, record counts."));
        return checks;
    }

    private static int countMatches(Pattern pattern, String text) {
        Matcher m = pattern.matcher(text);
        int count = 0;
        while (m.find()) count++;
        return count;
    }
}