package com.coachingerp.exam.dto;

import java.time.LocalDate;

public record BatchExamSummaryResponse(
        Long examId,
        String examName,
        LocalDate examDate,
        Integer totalMarks
) {
}
