package com.coachingerp.admin.dto;

import com.coachingerp.entity.Gender;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateStudentRequest(
        @NotBlank String firstName,
        @NotBlank String attendanceId,
        @NotBlank String phoneNumber1,
        String phoneNumber2,
        @NotNull Gender gender,
        @NotNull LocalDate dateOfAdmission,
        @NotNull @DecimalMin("0.0") BigDecimal fees,
        @NotNull Long batchId,
        boolean active
) {
}
