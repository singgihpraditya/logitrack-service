package com.example.logitrack.controller;

import com.example.logitrack.dto.response.ApiResponse;
import com.example.logitrack.dto.response.DashboardResponse;
import com.example.logitrack.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Data ringkasan KPI untuk halaman dashboard")
@SecurityRequirement(name = "bearerAuth")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Ringkasan KPI: total pengiriman, status masing-masing, dan 10 pengiriman terbaru.
     */
    @GetMapping("/summary")
    @Operation(summary = "Ringkasan Dashboard", description = "KPI cards: total, terkirim, transit, terlambat, armada")
    public ResponseEntity<ApiResponse<DashboardResponse>> getSummary() {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getSummary()));
    }
}
