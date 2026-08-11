package com.coachingerp.student;

import com.coachingerp.common.dto.ApiResponse;
import com.coachingerp.student.dto.DeviceTokenRequest;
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
@RequestMapping("/api/student/device-token")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class StudentDeviceTokenController {

    private final StudentDeviceTokenService tokenService;

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> upsert(@Valid @RequestBody DeviceTokenRequest request) {
        tokenService.saveToken(SecurityUtils.currentUser().getId(), request);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Device token saved")
                .timestamp(LocalDateTime.now())
                .build());
    }
}
