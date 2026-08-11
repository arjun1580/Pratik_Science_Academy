package com.coachingerp.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record UpdateTeacherRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank String phone,
        String qualification,
        String specialization,
        @NotNull LocalDate joiningDate,
        boolean active
) {
}
