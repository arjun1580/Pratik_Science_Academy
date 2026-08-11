package com.coachingerp.exam.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BatchExamMarkResponse(
        Long markId,
        Long batchId,
        String batchName,
        Long examId,
        String examName,
        LocalDate examDate,
        Long studentId,
        String studentName,
        Integer totalMarks,
        BigDecimal marksObtained,
        BigDecimal percentage,
        String remarks
) {
}
