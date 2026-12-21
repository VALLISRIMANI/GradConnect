package com.gradconnect.controller;

import com.gradconnect.dto.JobDetailResponse;
import com.gradconnect.dto.JobRequest;
import com.gradconnect.dto.JobSummaryResponse;
import com.gradconnect.dto.PageResponse;
import com.gradconnect.service.AdminJobService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

// "/api/admin/**" is already restricted to ADMIN in SecurityConfig.
@RestController
@RequestMapping("/api/admin/jobs")
@SecurityRequirement(name = "bearerAuth")
public class AdminJobController {

    private final AdminJobService adminJobService;

    public AdminJobController(AdminJobService adminJobService) {
        this.adminJobService = adminJobService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobDetailResponse create(@Valid @RequestBody JobRequest request) {
        return adminJobService.create(request);
    }

    @PutMapping("/{id}")
    public JobDetailResponse update(@PathVariable Long id, @Valid @RequestBody JobRequest request) {
        return adminJobService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable Long id) {
        adminJobService.deactivate(id);
    }

    @GetMapping
    public PageResponse<JobSummaryResponse> list(@RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "10") int size) {
        return adminJobService.list(page, size);
    }
}