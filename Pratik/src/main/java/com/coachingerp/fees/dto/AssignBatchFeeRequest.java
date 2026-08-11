package com.coachingerp.fees.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record AssignBatchFeeRequest(
        @NotNull Long batchId,
        LocalDate dueDate
) {
}
