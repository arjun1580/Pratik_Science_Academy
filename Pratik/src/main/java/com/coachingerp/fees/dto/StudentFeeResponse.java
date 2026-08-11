package com.coachingerp.fees.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record StudentFeeResponse(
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
