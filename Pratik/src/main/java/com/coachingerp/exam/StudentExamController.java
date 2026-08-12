package com.coachingerp.exam;

import com.coachingerp.common.dto.ApiResponse;
import com.coachingerp.exam.dto.StudentExamResultResponse;
import com.coachingerp.service.EntityLookupService;
import com.coachingerp.util.SecurityUtils;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/exams/results")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class StudentExamController {

    private final ExamService examService;
    private final EntityLookupService lookupService;

    @GetMapping()
    public ResponseEntity<ApiResponse<List<StudentExamResultResponse>>> list() {
        Long studentId = lookupService.studentByUserId(SecurityUtils.currentUser().getId()).getId();
        return ResponseEntity.ok(ApiResponse.<List<StudentExamResultResponse>>builder()
                .success(true).message("Exam results fetched").data(examService.studentResults(studentId)).timestamp(LocalDateTime.now()).build());
    }

    @GetMapping("/{examId}")
    public ResponseEntity<ApiResponse<StudentExamResultResponse>> detail(@PathVariable Long examId) {
        Long studentId = lookupService.studentByUserId(SecurityUtils.currentUser().getId()).getId();
        return ResponseEntity.ok(ApiResponse.<StudentExamResultResponse>builder()
                .success(true).message("Exam result fetched").data(examService.studentResult(studentId, examId)).timestamp(LocalDateTime.now()).build());
    }
}
