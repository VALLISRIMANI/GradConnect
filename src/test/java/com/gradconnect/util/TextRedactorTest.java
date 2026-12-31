package com.gradconnect.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TextRedactorTest {

    @Test
    void redactsEmailAndPhone_butKeepsYearsAndGrades() {
        String out = TextRedactor.redactContactDetails(
                "Asha asha@example.com, +91 98765 43210. B.Tech 2023 - 2027, CGPA 8.4");

        assertFalse(out.contains("asha@example.com"));
        assertFalse(out.contains("98765"));
        assertTrue(out.contains("[EMAIL]"));
        assertTrue(out.contains("[PHONE]"));
        assertTrue(out.contains("2023 - 2027"));
        assertTrue(out.contains("8.4"));
    }
}