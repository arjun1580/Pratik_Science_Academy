package com.coachingerp.admin.dto;

import com.coachingerp.entity.EnrollmentStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record EnrollmentRequest(
        @NotNull Long studentId,
        @NotNull Long batchId,
        @NotNull LocalDate enrollmentDate,
        @NotNull EnrollmentStatus status
) {
}
