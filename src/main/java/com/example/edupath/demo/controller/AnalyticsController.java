package com.example.edupath.demo.controller;

import com.example.edupath.demo.dto.ApiResponse;
import com.example.edupath.demo.dto.PlacementDashboardDto;
import com.example.edupath.demo.service.PlacementAnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final PlacementAnalyticsService analyticsService;

    public AnalyticsController(PlacementAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<PlacementDashboardDto>> getDashboard(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Placement analytics dashboard computed", analyticsService.buildDashboard(authentication.getName())));
    }
}
