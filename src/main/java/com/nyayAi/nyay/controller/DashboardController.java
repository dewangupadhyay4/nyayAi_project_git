package com.nyayAi.nyay.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.nyayAi.nyay.dto.ApiResponse;
import com.nyayAi.nyay.dto.DashboardDto;
import com.nyayAi.nyay.dto.UserDetailsImpl;
import com.nyayAi.nyay.service.DashboardService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/dashboard")
@Tag(name = "Dashboard", description = "Role-based dashboards and cause list")
public class DashboardController {

    @Autowired private DashboardService dashboardService;

    @GetMapping("/judge")
    @PreAuthorize("hasRole('JUDGE')")
    @Operation(summary = "Judge dashboard with cause list, pending adjournments, stats")
    public ResponseEntity<ApiResponse<DashboardDto.JudgeDashboard>> getJudgeDashboard(
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getJudgeDashboard(currentUser)));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasAnyRole('ADMIN', 'COURT_STAFF')")
    @Operation(summary = "Admin dashboard with system-wide analytics")
    public ResponseEntity<ApiResponse<DashboardDto.AdminDashboard>> getAdminDashboard() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getAdminDashboard()));
    }

    @GetMapping("/citizen")
    @Operation(summary = "Citizen dashboard with own cases")
    public ResponseEntity<ApiResponse<DashboardDto.CitizenDashboard>> getCitizenDashboard(
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getCitizenDashboard(currentUser)));
    }

    @GetMapping("/cause-list")
    @PreAuthorize("hasRole('JUDGE')")
    @Operation(summary = "Generate daily smart cause list for a specific date")
    public ResponseEntity<ApiResponse<List<DashboardDto.CauseListEntry>>> getCauseList(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @AuthenticationPrincipal UserDetailsImpl currentUser) {
        if (date == null) date = LocalDate.now();
        return ResponseEntity.ok(ApiResponse.success(dashboardService.generateCauseList(date, currentUser)));
    }
}
