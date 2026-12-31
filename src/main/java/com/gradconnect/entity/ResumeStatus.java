package com.gradconnect.entity;

public enum ResumeStatus {
    TEXT_EXTRACTED,     // PDF text saved, AI data not available yet
    DATA_EXTRACTED,     // AI extracted structured data
    EXTRACTION_FAILED   // AI step failed; the user can retry
}