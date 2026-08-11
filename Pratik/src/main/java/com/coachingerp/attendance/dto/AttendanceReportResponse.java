package com.coachingerp.attendance.dto;

import java.time.LocalDate;

public record AttendanceReportResponse(
        Long attendanceId,
        Long studentId,
        String studentName,
        LocalDate attendanceDate,
        String punchInTime,
        String punchOutTime,
        String status,
        String remarks
) {
}
