package com.coachingerp.admin.dto;

// email removed; use username instead
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateTeacherRequest(
        @NotBlank String username,
        @NotBlank String password,
        @NotBlank String employeeCode,
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank String phone,
        String qualification,
        String specialization,
        @NotNull LocalDate joiningDate
) {
}
