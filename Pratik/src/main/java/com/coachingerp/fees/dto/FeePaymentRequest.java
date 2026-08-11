package com.coachingerp.fees.dto;

import com.coachingerp.entity.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record FeePaymentRequest(
        @NotNull Long studentFeeId,
        @NotNull @DecimalMin("0.0") BigDecimal amount,
        @NotNull LocalDate paymentDate,
        @NotNull PaymentMethod paymentMethod,
        String remarks
) {
}
