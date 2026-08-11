package com.coachingerp.fees;

import com.coachingerp.common.dto.ApiResponse;
import com.coachingerp.fees.dto.AssignBatchFeeRequest;
import com.coachingerp.fees.dto.BatchStudentFeeResponse;
import com.coachingerp.fees.dto.AssignFeeRequest;
import com.coachingerp.fees.dto.FeePaymentRequest;
import com.coachingerp.fees.dto.FeePaymentUpdateRequest;
import com.coachingerp.fees.dto.StudentFeeResponse;
import com.coachingerp.fees.dto.StudentFeeUpdateRequest;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/fees")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminFeeController {

    private final FeeService feeService;

    @PostMapping({"/assign", "/assign/student"})
    public ResponseEntity<ApiResponse<StudentFeeResponse>> assign(@Valid @RequestBody AssignFeeRequest request) {
        return ok("Fee assigned", feeService.assignFee(request));
    }

    @PostMapping("/assign/batch")
    public ResponseEntity<ApiResponse<List<StudentFeeResponse>>> assignBatch(@Valid @RequestBody AssignBatchFeeRequest request) {
        return ok("Batch fees assigned", feeService.assignBatchFee(request));
    }

    @PostMapping("/payment")
    public ResponseEntity<ApiResponse<StudentFeeResponse>> payment(@Valid @RequestBody FeePaymentRequest request) {
        return ok("Payment recorded", feeService.recordPayment(request));
    }

    @PutMapping("/payment/{paymentId}")
    public ResponseEntity<ApiResponse<StudentFeeResponse>> updatePayment(@PathVariable Long paymentId,
                                                                         @Valid @RequestBody FeePaymentUpdateRequest request) {
        return ok("Payment updated", feeService.updatePayment(paymentId, request));
    }

    @PutMapping("/{studentFeeId}")
    public ResponseEntity<ApiResponse<StudentFeeResponse>> updateStudentFee(@PathVariable Long studentFeeId,
                                                                            @Valid @RequestBody StudentFeeUpdateRequest request) {
        return ok("Student fee updated", feeService.updateStudentFee(studentFeeId, request));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<StudentFeeResponse>>> byStudent(@PathVariable Long studentId) {
        return ok("Fees fetched", feeService.feesByStudent(studentId));
    }

    @GetMapping("/batch/{batchId}")
    public ResponseEntity<ApiResponse<List<BatchStudentFeeResponse>>> byBatch(@PathVariable Long batchId) {
        return ok("Batch fees fetched", feeService.feesByBatch(batchId));
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(String message, T data) {
        return ResponseEntity.ok(ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build());
    }
}
