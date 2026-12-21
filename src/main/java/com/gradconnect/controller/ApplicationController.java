package com.gradconnect.controller;

import com.gradconnect.dto.*;
import com.gradconnect.entity.ApplicationStatus;
import com.gradconnect.service.ApplicationService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applications")
@SecurityRequirement(name = "bearerAuth")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationDetailResponse create(Authentication auth, @Valid @RequestBody CreateApplicationRequest request) {
        return applicationService.create(auth.getName(), request);
    }

    @GetMapping
    public PageResponse<ApplicationSummaryResponse> list(Authentication auth,
                                                         @RequestParam(required = false) ApplicationStatus status,
                                                         @RequestParam(defaultValue = "0") int page,
                                                         @RequestParam(defaultValue = "10") int size) {
        return applicationService.list(auth.getName(), status, page, size);
    }

    @GetMapping("/{id}")
    public ApplicationDetailResponse get(Authentication auth, @PathVariable Long id) {
        return applicationService.get(auth.getName(), id);
    }

    @PatchMapping("/{id}/status")
    public ApplicationDetailResponse updateStatus(Authentication auth, @PathVariable Long id,
                                                  @Valid @RequestBody UpdateStatusRequest request) {
        return applicationService.updateStatus(auth.getName(), id, request);
    }

    @PutMapping("/{id}/notes")
    public ApplicationDetailResponse updateNotes(Authentication auth, @PathVariable Long id,
                                                 @Valid @RequestBody UpdateNotesRequest request) {
        return applicationService.updateNotes(auth.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication auth, @PathVariable Long id) {
        applicationService.delete(auth.getName(), id);
    }
}