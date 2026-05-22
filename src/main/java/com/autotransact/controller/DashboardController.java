package com.autotransact.controller;

import com.autotransact.dto.DashboardOverviewDto;
import com.autotransact.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/overview")
    @PreAuthorize("hasAnyRole('ADMIN','ACCOUNTANT','VIEWER')")
    public DashboardOverviewDto overview() {
        return dashboardService.getOverview();
    }
}
