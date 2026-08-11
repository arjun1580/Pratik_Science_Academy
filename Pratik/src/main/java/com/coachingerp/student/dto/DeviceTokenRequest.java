package com.coachingerp.student.dto;

import com.coachingerp.entity.DeviceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DeviceTokenRequest(
        @NotBlank String fcmToken,
        @NotNull DeviceType deviceType
) {
}
