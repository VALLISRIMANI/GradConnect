package com.gradconnect.util;

import com.gradconnect.dto.CheckItem;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ResumeCheckerTest {

    @Test
    void completeResume_passesEveryCheck() {
        String text = "Asha Rao asha@example.com +91 98765 43210 github.com/asha\n"
                + "Education B.Tech\nSkills Java\nProjects Order System\nInternship at Acme\n"
                + "Improved API speed by 40% and served 500+ users. Reduced errors by 25%. "
                + "word ".repeat(200);

        assertTrue(ResumeChecker.run(text).stream().allMatch(CheckItem::passed));
    }

    @Test
    void almostEmptyResume_failsMostChecks() {
        long failed = ResumeChecker.run("hello").stream().filter(c -> !c.passed()).count();
        assertTrue(failed >= 8);
    }
}