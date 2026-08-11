package com.coachingerp.attendance.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record AttendancePunchOutRequest(
        @NotNull Long studentId,
        @NotNull LocalDate attendanceDate,
        @NotNull LocalDateTime punchOutTime,
        String remarks
) {
}
