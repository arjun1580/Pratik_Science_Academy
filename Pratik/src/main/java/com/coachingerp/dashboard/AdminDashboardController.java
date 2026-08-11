package com.coachingerp.dashboard;

import com.coachingerp.common.dto.ApiResponse;
import com.coachingerp.dashboard.dto.AdminDashboardResponse;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<ApiResponse<AdminDashboardResponse>> dashboard() {
        return ResponseEntity.ok(ApiResponse.<AdminDashboardResponse>builder()
                .success(true).message("Dashboard fetched").data(dashboardService.adminDashboard()).timestamp(LocalDateTime.now()).build());
    }
}
