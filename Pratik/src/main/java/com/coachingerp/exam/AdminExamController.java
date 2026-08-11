package com.coachingerp.exam;

import com.coachingerp.common.dto.ApiResponse;
import com.coachingerp.exam.dto.ExamMarkRequest;
import com.coachingerp.exam.dto.ExamMarkUpdateRequest;
import com.coachingerp.exam.dto.ExamRequest;
import com.coachingerp.exam.dto.ExamResponse;
import com.coachingerp.exam.dto.BatchExamComparisonResponse;
import com.coachingerp.exam.dto.BatchExamMarkResponse;
import com.coachingerp.exam.dto.StudentExamResultResponse;
import com.coachingerp.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/exams")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Exam Admin", description = "Create exams and record or update marks for students")
public class AdminExamController {

    private final ExamService examService;

    @PostMapping
    public ResponseEntity<ApiResponse<ExamResponse>> create(@Valid @RequestBody ExamRequest request) {
        return ok("Exam created", examService.create(SecurityUtils.currentUser().getId(), request));
    }

    @PutMapping("/{examId}")
    public ResponseEntity<ApiResponse<ExamResponse>> update(@PathVariable Long examId, @Valid @RequestBody ExamRequest request) {
        return ok("Exam updated", examService.update(examId, SecurityUtils.currentUser().getId(), request));
    }

    @DeleteMapping("/{examId}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long examId) {
        examService.delete(examId);
        return ResponseEntity.ok(ApiResponse.<Void>builder().success(true).message("Exam deleted").timestamp(LocalDateTime.now()).build());
    }

    @PostMapping("/marks")
    @Operation(
            summary = "Upload student marks",
            description = "Assigns marks for a specific student in a specific exam and calculates the percentage from total marks."
    )
    public ResponseEntity<ApiResponse<StudentExamResultResponse>> uploadMarks(@Valid @RequestBody ExamMarkRequest request) {
        return ok("Marks uploaded", examService.uploadMarks(request));
    }

    @PutMapping("/marks/{markId}")
    @Operation(
            summary = "Update student marks",
            description = "Updates the marks and remarks for an existing student exam mark record."
    )
    public ResponseEntity<ApiResponse<StudentExamResultResponse>> updateMarks(@PathVariable Long markId,
                                                                              @Valid @RequestBody ExamMarkUpdateRequest request) {
        return ok("Marks updated", examService.updateMarks(markId, request));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ExamResponse>>> list() {
        return ok("Exams fetched", examService.examsByTeacher(SecurityUtils.currentUser().getId()));
    }

    @GetMapping("/{examId}")
    public ResponseEntity<ApiResponse<ExamResponse>> detail(@PathVariable Long examId) {
        return ok("Exam fetched", examService.examDetails(examId));
    }

    @GetMapping("/batch/{batchId}/marks")
    @Operation(
            summary = "Fetch batch exam marks",
            description = "Returns every student exam mark row for all exams in the selected batch."
    )
    public ResponseEntity<ApiResponse<List<BatchExamMarkResponse>>> batchMarks(@PathVariable Long batchId) {
        return ok("Batch exam marks fetched", examService.batchResults(batchId));
    }

    @GetMapping("/batch/{batchId}/comparison")
    @Operation(
            summary = "Fetch batch exam comparison",
            description = "Returns all exams in a batch together with every student's marks for side-by-side comparison."
    )
    public ResponseEntity<ApiResponse<BatchExamComparisonResponse>> batchComparison(@PathVariable Long batchId) {
        return ok("Batch exam comparison fetched", examService.batchComparison(batchId));
    }

    @GetMapping("/batch/{batchId}/list")
    @Operation(
            summary = "Fetch exams for a batch",
            description = "Returns all exams configured for the selected batch so the admin can choose one from a dropdown."
    )
    public ResponseEntity<ApiResponse<List<ExamResponse>>> examsByBatch(@PathVariable Long batchId) {
        return ok("Batch exams fetched", examService.examsByBatch(batchId));
    }

    @GetMapping("/{examId}/marks")
    @Operation(
            summary = "Fetch marks for one exam",
            description = "Returns every student mark row for the selected exam."
    )
    public ResponseEntity<ApiResponse<List<BatchExamMarkResponse>>> examMarks(@PathVariable Long examId) {
        return ok("Exam marks fetched", examService.examResults(examId));
    }

    @GetMapping("/students/{studentId}/marks")
    @Operation(
            summary = "Fetch all marks for one student",
            description = "Returns the exam result history for the selected student across all exams."
    )
    public ResponseEntity<ApiResponse<List<StudentExamResultResponse>>> studentMarks(@PathVariable Long studentId) {
        return ok("Student exam marks fetched", examService.studentResults(studentId));
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(String message, T data) {
        return ResponseEntity.ok(ApiResponse.<T>builder().success(true).message(message).data(data).timestamp(LocalDateTime.now()).build());
    }
}
