package com.gradconnect.dto;

public record ApplyToProfileRequest(
        boolean applySkills,        // merged with your existing skills
        boolean applyEducation,     // replaces your education list
        boolean applyProjects       // replaces your projects list
) { }