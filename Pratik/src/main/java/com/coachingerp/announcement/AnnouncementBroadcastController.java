package com.coachingerp.announcement;

import com.coachingerp.announcement.dto.AnnouncementBroadcastResponse;
import com.coachingerp.announcement.dto.BroadcastAnnouncementRequest;
import com.coachingerp.common.dto.ApiResponse;
import com.coachingerp.util.SecurityUtils;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
public class AnnouncementBroadcastController {

    private final AnnouncementService announcementService;

    @PostMapping
    public ResponseEntity<ApiResponse<AnnouncementBroadcastResponse>> create(@Valid @RequestBody BroadcastAnnouncementRequest request) {
        AnnouncementBroadcastResponse response = announcementService.broadcast(SecurityUtils.currentUser().getId(), request);
        return ResponseEntity.ok(ApiResponse.<AnnouncementBroadcastResponse>builder()
                .success(true)
                .message("Announcement sent")
                .data(response)
                .timestamp(LocalDateTime.now())
                .build());
    }
}
