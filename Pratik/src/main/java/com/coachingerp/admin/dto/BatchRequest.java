package com.coachingerp.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Batch create/update request")
public record BatchRequest(
        @Schema(description = "Unique batch code", example = "PHY-2026-A")
        @NotBlank String batchCode,
        @Schema(description = "Display name of the batch", example = "Physics Morning Batch")
        @NotBlank String batchName,
        @Schema(description = "Optional batch description", example = "Weekday batch for Class 12 physics")
        String description,
        @Schema(description = "Batch duration in months", example = "12")
        @NotNull Integer durationMonths,
        @Schema(description = "Total fee for the batch", example = "25000.00")
        @NotNull @DecimalMin(value = "0.00", inclusive = true) BigDecimal totalFee,
        @Schema(description = "Batch start date", example = "2026-07-01")
        @NotNull LocalDate startDate,
        @Schema(description = "Optional batch end date", example = "2027-06-30")
        LocalDate endDate,
        @Schema(description = "Whether the batch is active", example = "true")
        boolean active
) {
}
