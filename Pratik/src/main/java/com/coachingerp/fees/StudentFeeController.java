package com.coachingerp.fees;

import com.coachingerp.common.dto.ApiResponse;
import com.coachingerp.fees.dto.StudentFeeResponse;
import com.coachingerp.service.EntityLookupService;
import com.coachingerp.util.SecurityUtils;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student/fees")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class StudentFeeController {

    private final FeeService feeService;
    private final EntityLookupService lookupService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<StudentFeeResponse>>> myFees() {
        Long studentId = lookupService.studentByUserId(SecurityUtils.currentUser().getId()).getId();
        return ResponseEntity.ok(ApiResponse.<List<StudentFeeResponse>>builder()
                .success(true)
                .message("Fees fetched")
                .data(feeService.feesByStudent(studentId))
                .timestamp(LocalDateTime.now())
                .build());
    }
}
