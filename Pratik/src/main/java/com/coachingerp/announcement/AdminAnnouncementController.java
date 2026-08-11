package com.coachingerp.announcement;

import com.coachingerp.announcement.dto.AnnouncementResponse;
import com.coachingerp.common.dto.ApiResponse;
import com.coachingerp.common.dto.PageResponse;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/announcements")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminAnnouncementController {

    private final AnnouncementService announcementService;

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        announcementService.delete(id);
        return ResponseEntity.ok(ApiResponse.<Void>builder().success(true).message("Announcement deleted").timestamp(LocalDateTime.now()).build());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<AnnouncementResponse>>> list(@RequestParam(defaultValue = "0") int page,
                                                                                @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.<PageResponse<AnnouncementResponse>>builder()
                .success(true)
                .message("Announcements fetched")
                .data(PageResponse.from(announcementService.list(PageRequest.of(page, size))))
                .timestamp(LocalDateTime.now())
                .build());
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(String message, T data) {
        return ResponseEntity.ok(ApiResponse.<T>builder().success(true).message(message).data(data).timestamp(LocalDateTime.now()).build());
    }
}
