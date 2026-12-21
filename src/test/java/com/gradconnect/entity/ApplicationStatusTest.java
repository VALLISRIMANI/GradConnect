package com.gradconnect.entity;

import org.junit.jupiter.api.Test;

import static com.gradconnect.entity.ApplicationStatus.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApplicationStatusTest {

    @Test
    void normalProgressionIsAllowed() {
        assertTrue(SAVED.canMoveTo(APPLIED));
        assertTrue(APPLIED.canMoveTo(INTERVIEW));
        assertTrue(INTERVIEW.canMoveTo(SELECTED));
        assertTrue(SELECTED.canMoveTo(OFFER));
    }

    @Test
    void skippingStagesAndClosedStatusesAreBlocked() {
        assertFalse(SAVED.canMoveTo(OFFER));
        assertFalse(APPLIED.canMoveTo(SAVED));
        assertTrue(OFFER.allowedNext().isEmpty());
        assertTrue(REJECTED.allowedNext().isEmpty());
    }
}