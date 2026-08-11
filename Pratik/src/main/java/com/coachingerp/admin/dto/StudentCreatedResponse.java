package com.coachingerp.admin.dto;

public record StudentCreatedResponse(
        StudentResponse student,
        String generatedPassword
) {
}
