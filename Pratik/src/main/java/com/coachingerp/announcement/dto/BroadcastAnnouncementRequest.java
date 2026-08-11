package com.coachingerp.announcement.dto;

import com.coachingerp.entity.AudienceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BroadcastAnnouncementRequest(
        @NotBlank String title,
        @NotBlank String message,
        @NotNull AudienceType audienceType,
        @NotNull @Positive Long audienceId
) {
}
