package com.coachingerp.attendance;

import com.coachingerp.attendance.dto.AttendanceResponse;
import com.coachingerp.common.dto.ApiResponse;
import com.coachingerp.service.EntityLookupService;
import com.coachingerp.util.SecurityUtils;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student/attendance")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class StudentAttendanceController {

    private final AttendanceService attendanceService;
    private final EntityLookupService lookupService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> current() {
        Long studentId = lookupService.studentByUserId(SecurityUtils.currentUser().getId()).getId();
        return ok(attendanceService.studentAttendance(studentId));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> history() {
        Long studentId = lookupService.studentByUserId(SecurityUtils.currentUser().getId()).getId();
        return ok(attendanceService.studentAttendance(studentId));
    }

    private ResponseEntity<ApiResponse<List<AttendanceResponse>>> ok(List<AttendanceResponse> data) {
        return ResponseEntity.ok(ApiResponse.<List<AttendanceResponse>>builder()
                .success(true)
                .message("Attendance fetched")
                .data(data)
                .timestamp(LocalDateTime.now())
                .build());
    }
}
