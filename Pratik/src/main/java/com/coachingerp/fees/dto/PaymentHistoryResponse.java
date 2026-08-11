package com.coachingerp.fees.dto;

import com.coachingerp.entity.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentHistoryResponse(
        Long paymentId,
        BigDecimal amount,
        LocalDate paymentDate,
        PaymentMethod paymentMethod,
        String remarks
) {
}
