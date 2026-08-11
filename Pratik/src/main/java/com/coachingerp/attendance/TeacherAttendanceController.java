package com.coachingerp.attendance;

import com.coachingerp.attendance.dto.AttendancePunchInRequest;
import com.coachingerp.attendance.dto.AttendancePunchOutRequest;
import com.coachingerp.attendance.dto.AttendanceResponse;
import com.coachingerp.attendance.dto.AttendanceUpdateRequest;
import com.coachingerp.common.dto.ApiResponse;
import com.coachingerp.util.SecurityUtils;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/teacher/attendance")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TEACHER')")
public class TeacherAttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/punch-in")
    public ResponseEntity<ApiResponse<AttendanceResponse>> punchIn(@Valid @RequestBody AttendancePunchInRequest request) {
        return ok("Punch-in recorded", attendanceService.punchIn(SecurityUtils.currentUser().getId(), request));
    }

    @PostMapping("/punch-out")
    public ResponseEntity<ApiResponse<AttendanceResponse>> punchOut(@Valid @RequestBody AttendancePunchOutRequest request) {
        return ok("Punch-out recorded", attendanceService.punchOut(SecurityUtils.currentUser().getId(), request));
    }

    @PutMapping("/{attendanceId}")
    public ResponseEntity<ApiResponse<AttendanceResponse>> update(@PathVariable Long attendanceId,
                                                                  @Valid @RequestBody AttendanceUpdateRequest request) {
        return ok("Attendance updated", attendanceService.update(attendanceId, SecurityUtils.currentUser().getId(), request));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> byStudent(@PathVariable Long studentId) {
        return ok("Attendance fetched", attendanceService.studentAttendance(studentId));
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(String message, T data) {
        return ResponseEntity.ok(ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build());
    }
}
