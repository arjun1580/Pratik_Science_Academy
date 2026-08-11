package com.coachingerp.dashboard;

import com.coachingerp.common.dto.ApiResponse;
import com.coachingerp.admin.dto.StudentResponse;
import com.coachingerp.dashboard.dto.StudentDashboardResponse;
import com.coachingerp.util.SecurityUtils;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class StudentDashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<ApiResponse<StudentDashboardResponse>> dashboard() {
        return ResponseEntity.ok(ApiResponse.<StudentDashboardResponse>builder()
                .success(true).message("Dashboard fetched").data(dashboardService.studentDashboard(SecurityUtils.currentUser().getId())).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<StudentResponse>> profile() {
        return ResponseEntity.ok(ApiResponse.<StudentResponse>builder()
                .success(true)
                .message("Student profile fetched")
                .data(dashboardService.studentProfile(SecurityUtils.currentUser().getId()))
                .timestamp(LocalDateTime.now())
                .build());
    }
}
