package com.coachingerp.attendance.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record AttendanceResponse(
        Long id,
        Long studentId,
        String studentName,
        LocalDate attendanceDate,
        LocalDateTime punchInTime,
        LocalDateTime punchOutTime,
        String remarks,
        Long markedByTeacherId
) {
}
