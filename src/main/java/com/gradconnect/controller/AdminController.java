package com.gradconnect.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    // Temporary endpoint to prove role-based access works. Real admin APIs come later.
    @GetMapping("/ping")
    public Map<String, String> ping() {
        return Map.of("message", "Hello, admin");
    }
}