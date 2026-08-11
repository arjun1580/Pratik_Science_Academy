package com.coachingerp.announcement;

import com.coachingerp.announcement.dto.AnnouncementResponse;
import com.coachingerp.common.dto.ApiResponse;
import com.coachingerp.common.dto.PageResponse;
import com.coachingerp.util.SecurityUtils;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student/announcements")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class StudentAnnouncementController {

    private final AnnouncementService announcementService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<AnnouncementResponse>>> list(@RequestParam(defaultValue = "0") int page,
                                                                                @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.<PageResponse<AnnouncementResponse>>builder()
                .success(true)
                .message("Announcements fetched")
                .data(PageResponse.from(announcementService.listForStudent(SecurityUtils.currentUser().getId(), PageRequest.of(page, size))))
                .timestamp(LocalDateTime.now())
                .build());
    }
}
