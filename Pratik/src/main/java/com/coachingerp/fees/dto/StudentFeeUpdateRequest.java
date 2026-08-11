package com.coachingerp.fees.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StudentFeeUpdateRequest(
        @NotNull Long batchId,
        @NotNull @DecimalMin("0.0") BigDecimal totalFee,
        LocalDate dueDate
) {
}
