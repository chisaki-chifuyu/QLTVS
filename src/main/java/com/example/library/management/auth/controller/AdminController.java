package com.example.library.management.auth.controller;

import com.example.library.management.auth.dto.DashboardStats;
import com.example.library.management.auth.dto.ReportRequest;
import com.example.library.management.auth.dto.ReportResponse;
import com.example.library.management.auth.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    @Autowired
    private AdminService adminService;
    @GetMapping("/dashboard/stats")
    public ResponseEntity<DashboardStats> getDashboardStats() {
        DashboardStats stats = adminService.getDashboardStats();
        return ResponseEntity.ok(stats);
    }
    @PostMapping("/reports/generate")
    public ResponseEntity<ReportResponse> generateReport(@Valid @RequestBody ReportRequest reportRequest) {
        ReportResponse report = adminService.generateReport(reportRequest);
        return ResponseEntity.ok(report);
    }
    @GetMapping("/reports/quick-stats")
    public ResponseEntity<DashboardStats> getQuickStats() {
        DashboardStats stats = adminService.getDashboardStats();
        return ResponseEntity.ok(stats);
    }
}
