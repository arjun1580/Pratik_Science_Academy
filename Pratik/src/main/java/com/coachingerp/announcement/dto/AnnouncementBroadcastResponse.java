package com.coachingerp.announcement.dto;

public record AnnouncementBroadcastResponse(
        Long announcementId,
        int sentCount
) {
}
