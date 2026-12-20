package com.gradconnect.controller;

import com.gradconnect.dto.SkillResponse;
import com.gradconnect.repository.SkillRepository;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/skills")
@SecurityRequirement(name = "bearerAuth")
public class SkillController {

    private final SkillRepository skillRepository;

    public SkillController(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    /** Autocomplete for the skill picker: GET /api/skills?q=spr */
    @GetMapping
    public List<SkillResponse> search(@RequestParam(defaultValue = "") String q) {
        return skillRepository.findTop20ByNameContainingIgnoreCaseOrderByNameAsc(q.trim()).stream()
                .map(s -> new SkillResponse(s.getId(), s.getName()))
                .toList();
    }
}