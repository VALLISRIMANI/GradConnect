package com.gradconnect.service;

import com.gradconnect.dto.MatchResult;
import com.gradconnect.entity.JobSkill;
import com.gradconnect.entity.Skill;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MatchServiceTest {

    private final MatchService matchService = new MatchService();

    private JobSkill js(String name, boolean required) {
        return new JobSkill(null, new Skill(name), required);
    }

    @Test
    void partialMatch_usesWeights() {
        List<JobSkill> skills = List.of(js("Java", true), js("Spring Boot", true),
                js("MySQL", true), js("Docker", false));

        MatchResult r = matchService.calculate(Set.of("java", "mysql"), skills);

        assertEquals(57, r.score());                       // earned 4 of 7
        assertEquals(List.of("Java", "MySQL"), r.matchedRequired());
        assertEquals(List.of("Spring Boot"), r.missingRequired());
        assertEquals(List.of("Docker"), r.missingPreferred());
        assertTrue(r.matchedPreferred().isEmpty());
    }

    @Test
    void fullMatch_scores100_andSpellingVariantsMatch() {
        List<JobSkill> skills = List.of(js("Spring Boot", true), js("Docker", false));

        MatchResult r = matchService.calculate(Set.of("springboot", "docker"), skills);

        assertEquals(100, r.score());
        assertTrue(r.missingRequired().isEmpty());
    }

    @Test
    void jobWithoutSkills_scoresZero() {
        MatchResult r = matchService.calculate(Set.of("java"), List.of());
        assertEquals(0, r.score());
    }

    @Test
    void readinessLabels() {
        assertEquals("Strong match", MatchService.readiness(80));
        assertEquals("Good potential", MatchService.readiness(57));
        assertEquals("Needs more skills", MatchService.readiness(20));
    }
}