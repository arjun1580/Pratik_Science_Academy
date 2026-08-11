package com.coachingerp.dashboard.dto;

import java.math.BigDecimal;

public record FeeSummary(
        BigDecimal totalFee,
        BigDecimal paidFee,
        BigDecimal remainingFee
) {
}
