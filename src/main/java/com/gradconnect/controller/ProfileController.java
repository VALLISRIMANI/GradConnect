package com.gradconnect.controller;

import com.gradconnect.dto.*;
import com.gradconnect.service.ProfileService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@SecurityRequirement(name = "bearerAuth")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ProfileResponse get(Authentication auth) {
        return profileService.getProfile(auth.getName());
    }

    @PutMapping
    public ProfileResponse updateBasics(Authentication auth, @Valid @RequestBody ProfileUpdateRequest request) {
        return profileService.updateBasics(auth.getName(), request);
    }

    @PutMapping("/educations")
    public ProfileResponse educations(Authentication auth, @Valid @RequestBody EducationsRequest request) {
        return profileService.replaceEducations(auth.getName(), request.educations());
    }

    @PutMapping("/projects")
    public ProfileResponse projects(Authentication auth, @Valid @RequestBody ProjectsRequest request) {
        return profileService.replaceProjects(auth.getName(), request.projects());
    }

    @PutMapping("/certifications")
    public ProfileResponse certifications(Authentication auth, @Valid @RequestBody CertificationsRequest request) {
        return profileService.replaceCertifications(auth.getName(), request.certifications());
    }

    @PutMapping("/skills")
    public ProfileResponse skills(Authentication auth, @Valid @RequestBody SkillsRequest request) {
        return profileService.replaceSkills(auth.getName(), request.skills());
    }
}