package com.coachingerp.student;

import com.coachingerp.common.dto.ApiResponse;
import com.coachingerp.student.dto.PushTokenRegisterRequest;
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
@RequestMapping("/api/device")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class DeviceRegistrationController {

    private final DeviceRegistrationService registrationService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(@Valid @RequestBody PushTokenRegisterRequest request) {
        registrationService.register(SecurityUtils.currentUser().getId(), request);
        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Device registered")
                .timestamp(LocalDateTime.now())
                .build());
    }
}
