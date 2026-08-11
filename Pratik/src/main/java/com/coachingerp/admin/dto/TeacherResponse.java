package com.coachingerp.admin.dto;

import java.time.LocalDate;

public record TeacherResponse(
        Long id,
        String username,
        String employeeCode,
        String firstName,
        String lastName,
        String phone,
        String qualification,
        String specialization,
        LocalDate joiningDate,
        boolean active
) {
}
