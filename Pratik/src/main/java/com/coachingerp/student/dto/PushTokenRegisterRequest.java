package com.coachingerp.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PushTokenRegisterRequest(
        @NotNull @Positive Long studentId,
        @NotBlank String token
) {
}
