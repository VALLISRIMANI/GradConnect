package com.gradconnect.controller;

import com.gradconnect.dto.AdminDashboardResponse;
import com.gradconnect.dto.UsageDashboardResponse;
import com.gradconnect.service.AdminDashboardService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// "/api/admin/**" is already ADMIN-only in SecurityConfig.
@RestController
@RequestMapping("/api/admin")
@SecurityRequirement(name = "bearerAuth")
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    public AdminDashboardController(AdminDashboardService adminDashboardService) {
        this.adminDashboardService = adminDashboardService;
    }

    @GetMapping("/dashboard")
    public AdminDashboardResponse dashboard() {
        return adminDashboardService.getDashboard();
    }

    @GetMapping("/usage")
    public UsageDashboardResponse usage(@RequestParam(defaultValue = "7") int days) {
        return adminDashboardService.getUsage(days);
    }
}