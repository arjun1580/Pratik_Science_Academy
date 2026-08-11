package com.coachingerp.exam.dto;

import java.time.LocalDate;

public record ExamResponse(
        Long examId,
        String examName,
        LocalDate examDate,
        Long batchId,
        String batchName,
        Integer totalMarks,
        String description,
        Long createdByTeacherId
) {
}
