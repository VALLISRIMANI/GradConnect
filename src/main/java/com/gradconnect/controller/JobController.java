package com.gradconnect.controller;

import com.gradconnect.dto.JobDetailResponse;
import com.gradconnect.dto.JobSummaryResponse;
import com.gradconnect.dto.PageResponse;
import com.gradconnect.dto.SkillGapResponse;
import com.gradconnect.entity.JobType;
import com.gradconnect.service.JobService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs")
@SecurityRequirement(name = "bearerAuth")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public PageResponse<JobSummaryResponse> search(
            Authentication auth,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) JobType jobType,
            @RequestParam(required = false) String skill,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return jobService.search(auth.getName(), keyword, location, jobType, skill, page, size);
    }

    @GetMapping("/{id}")
    public JobDetailResponse get(Authentication auth, @PathVariable Long id) {
        return jobService.getJob(auth.getName(), id);
    }

    @GetMapping("/{id}/match")
    public SkillGapResponse match(Authentication auth, @PathVariable Long id) {
        return jobService.getMatch(auth.getName(), id);
    }
}