package com.coachingerp.fees.dto;

import com.coachingerp.entity.EnrollmentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record BatchStudentFeeResponse(
        Long enrollmentId,
        Long studentId,
        String studentCode,
        String studentName,
        EnrollmentStatus enrollmentStatus,
        Long studentFeeId,
        Long batchId,
        String batchName,
        BigDecimal totalFee,
        BigDecimal paidFee,
        BigDecimal remainingFee,
        LocalDate dueDate,
        List<PaymentHistoryResponse> paymentHistory
) {
}
