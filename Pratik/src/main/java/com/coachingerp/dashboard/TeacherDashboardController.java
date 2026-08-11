package com.coachingerp.dashboard;

import com.coachingerp.common.dto.ApiResponse;
import com.coachingerp.dashboard.dto.TeacherDashboardResponse;
import com.coachingerp.util.SecurityUtils;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teacher/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TEACHER')")
public class TeacherDashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<ApiResponse<TeacherDashboardResponse>> dashboard() {
        return ResponseEntity.ok(ApiResponse.<TeacherDashboardResponse>builder()
                .success(true).message("Dashboard fetched").data(dashboardService.teacherDashboard(SecurityUtils.currentUser().getId())).timestamp(LocalDateTime.now()).build());
    }
}
