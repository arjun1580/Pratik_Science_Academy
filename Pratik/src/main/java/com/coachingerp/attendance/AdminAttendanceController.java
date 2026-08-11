package com.coachingerp.attendance;

import com.coachingerp.attendance.dto.AttendanceResponse;
import com.coachingerp.attendance.dto.AttendanceReportResponse;
import com.coachingerp.common.dto.ApiResponse;
import com.coachingerp.common.dto.PageResponse;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/attendance")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminAttendanceController {

    private final AttendanceService attendanceService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<AttendanceResponse>>> all(@RequestParam(defaultValue = "0") int page,
                                                                             @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.<PageResponse<AttendanceResponse>>builder()
                .success(true)
                .message("Attendance fetched")
                .data(PageResponse.from(attendanceService.adminAttendance(PageRequest.of(page, size))))
                .timestamp(LocalDateTime.now())
                .build());
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<PageResponse<AttendanceReportResponse>>> byStudent(@PathVariable Long studentId,
                                                                                         @RequestParam(defaultValue = "0") int page,
                                                                                         @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.<PageResponse<AttendanceReportResponse>>builder()
                .success(true)
                .message("Attendance records fetched successfully")
                .data(PageResponse.from(attendanceService.adminAttendanceReportByStudent(studentId, PageRequest.of(page, size))))
                .timestamp(LocalDateTime.now())
                .build());
    }

    @GetMapping("/batch/{batchId}")
    public ResponseEntity<ApiResponse<PageResponse<AttendanceReportResponse>>> byBatch(@PathVariable Long batchId,
                                                                                        @RequestParam(defaultValue = "0") int page,
                                                                                        @RequestParam(defaultValue = "100") int size) {
        return ResponseEntity.ok(ApiResponse.<PageResponse<AttendanceReportResponse>>builder()
                .success(true)
                .message("Attendance records fetched successfully")
                .data(PageResponse.from(attendanceService.adminAttendanceReportByBatch(batchId, PageRequest.of(page, size))))
                .timestamp(LocalDateTime.now())
                .build());
    }
}
