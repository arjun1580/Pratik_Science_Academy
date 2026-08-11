package com.coachingerp.admin.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Batch details returned by the API")
public record BatchResponse(
        @Schema(description = "Batch identifier", example = "1")
        Long id,
        @Schema(description = "Unique batch code", example = "PHY-2026-A")
        String batchCode,
        @Schema(description = "Display name of the batch", example = "Physics Morning Batch")
        String batchName,
        @Schema(description = "Optional batch description", example = "Weekday batch for Class 12 physics")
        String description,
        @Schema(description = "Batch duration in months", example = "12")
        Integer durationMonths,
        @Schema(description = "Total fee configured for the batch", example = "25000.00")
        BigDecimal totalFee,
        @Schema(description = "Batch start date", example = "2026-07-01")
        LocalDate startDate,
        @Schema(description = "Optional batch end date", example = "2027-06-30")
        LocalDate endDate,
        @Schema(description = "Whether the batch is active", example = "true")
        boolean active
) {
}
