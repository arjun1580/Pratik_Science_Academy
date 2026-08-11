package com.coachingerp.attendance.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record AttendanceUpdateRequest(
        @NotNull LocalDateTime punchInTime,
        LocalDateTime punchOutTime,
        String remarks
) {
}
