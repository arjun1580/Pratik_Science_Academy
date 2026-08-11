package com.coachingerp.announcement.dto;

import java.time.LocalDateTime;

public record AnnouncementResponse(
        Long id,
        String title,
        String message,
        Long createdBy,
        LocalDateTime createdAt
) {
}
