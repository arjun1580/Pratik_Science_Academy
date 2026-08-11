package com.coachingerp.exam.dto;

import java.math.BigDecimal;

public record BatchStudentExamMarkResponse(
        Long examId,
        Long markId,
        BigDecimal marksObtained,
        BigDecimal percentage,
        String remarks
) {
}
