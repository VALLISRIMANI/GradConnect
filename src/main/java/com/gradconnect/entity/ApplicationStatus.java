package com.gradconnect.entity;

import java.util.EnumSet;
import java.util.Set;

public enum ApplicationStatus {
    SAVED, APPLIED, ASSESSMENT, INTERVIEW, SELECTED, REJECTED, OFFER;

    /** The statuses this one is allowed to move to. This is the whole workflow. */
    public Set<ApplicationStatus> allowedNext() {
        return switch (this) {
            case SAVED      -> EnumSet.of(APPLIED);
            case APPLIED    -> EnumSet.of(ASSESSMENT, INTERVIEW, REJECTED);
            case ASSESSMENT -> EnumSet.of(INTERVIEW, REJECTED);
            case INTERVIEW  -> EnumSet.of(SELECTED, REJECTED);
            case SELECTED   -> EnumSet.of(OFFER, REJECTED);
            case OFFER, REJECTED -> EnumSet.noneOf(ApplicationStatus.class);   // final states
        };
    }

    public boolean canMoveTo(ApplicationStatus next) {
        return allowedNext().contains(next);
    }
}