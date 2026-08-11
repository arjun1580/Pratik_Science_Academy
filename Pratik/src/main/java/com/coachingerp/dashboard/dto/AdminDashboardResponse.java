package com.coachingerp.dashboard.dto;

import java.math.BigDecimal;

public record AdminDashboardResponse(
        long totalStudents,
        long totalTeachers,
        long totalBatches,
        BigDecimal totalFeeCollected,
        BigDecimal totalPendingFee,
        long todayAttendanceCount
) {
}
