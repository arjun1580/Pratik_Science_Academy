package com.coachingerp.exam.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StudentExamResultResponse(
        Long markId,
        Long examId,
        String examName,
        LocalDate examDate,
        Integer totalMarks,
        BigDecimal marksObtained,
        BigDecimal percentage,
        String remarks
) {
}
