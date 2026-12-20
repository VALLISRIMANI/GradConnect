package com.gradconnect.util;

import java.util.Locale;

public final class SkillNormalizer {

    private SkillNormalizer() { }

    /** "Spring Boot", "spring-boot", "SpringBoot" -> "springboot". Keeps + and # (C++, C#). */
    public static String normalize(String name) {
        if (name == null) return "";
        return name.toLowerCase(Locale.ROOT).replaceAll("[\\s\\-_.]", "");
    }
}