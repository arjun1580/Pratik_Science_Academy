package com.coachingerp.exam.dto;

import java.util.List;

public record BatchExamComparisonResponse(
        Long batchId,
        String batchName,
        List<BatchExamSummaryResponse> exams,
        List<BatchStudentComparisonResponse> students
) {
}
