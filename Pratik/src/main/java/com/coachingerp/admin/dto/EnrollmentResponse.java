package com.coachingerp.admin.dto;

import com.coachingerp.entity.EnrollmentStatus;
import java.time.LocalDate;

public record EnrollmentResponse(
        Long id,
        Long studentId,
        String studentName,
        Long batchId,
        String batchName,
        LocalDate enrollmentDate,
        EnrollmentStatus status
) {
}
