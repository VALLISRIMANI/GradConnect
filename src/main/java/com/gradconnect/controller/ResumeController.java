package com.gradconnect.controller;

import com.gradconnect.dto.*;
import com.gradconnect.service.ResumeService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/resumes")
@SecurityRequirement(name = "bearerAuth")
public class ResumeController {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ResumeDetailResponse upload(Authentication auth, @RequestParam("file") MultipartFile file) {
        return resumeService.upload(auth.getName(), file);
    }

    @GetMapping
    public List<ResumeSummaryResponse> list(Authentication auth) {
        return resumeService.list(auth.getName());
    }

    @GetMapping("/{id}")
    public ResumeDetailResponse get(Authentication auth, @PathVariable Long id) {
        return resumeService.get(auth.getName(), id);
    }

    @PostMapping("/{id}/extract")
    public ResumeDetailResponse extract(Authentication auth, @PathVariable Long id) {
        return resumeService.extract(auth.getName(), id);
    }

    @PostMapping("/{id}/apply")
    public ProfileResponse apply(Authentication auth, @PathVariable Long id,
                                 @RequestBody ApplyToProfileRequest request) {
        return resumeService.applyToProfile(auth.getName(), id, request);
    }

    @PostMapping("/{id}/analyze")
    public ResumeAnalysisResponse analyze(Authentication auth, @PathVariable Long id,
                                          @Valid @RequestBody(required = false) AnalyzeRequest request) {
        return resumeService.analyze(auth.getName(), id, request == null ? null : request.targetRole());
    }

    @GetMapping("/{id}/analyses")
    public List<ResumeAnalysisResponse> analyses(Authentication auth, @PathVariable Long id) {
        return resumeService.listAnalyses(auth.getName(), id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication auth, @PathVariable Long id) {
        resumeService.delete(auth.getName(), id);
    }
}