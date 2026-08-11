package com.coachingerp.admin.dto;

import com.coachingerp.entity.Gender;
import java.math.BigDecimal;
import java.time.LocalDate;

public record StudentResponse(
        Long id,
        String studentCode,
        String attendanceId,
        String firstName,
        Gender gender,
        LocalDate dateOfBirth,
        String phoneNumber1,
        String phoneNumber2,
        String address,
        LocalDate dateOfAdmission,
        BigDecimal fees,
        Long batchId,
        boolean active
) {
}
