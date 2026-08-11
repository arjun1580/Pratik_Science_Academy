package com.coachingerp.exam.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record ExamMarkUpdateRequest(
        @NotNull @DecimalMin("0.0") BigDecimal marksObtained,
        String remarks
) {
}
