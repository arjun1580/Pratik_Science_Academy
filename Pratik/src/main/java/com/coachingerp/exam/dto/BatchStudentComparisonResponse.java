package com.coachingerp.exam.dto;

import java.util.List;

public record BatchStudentComparisonResponse(
        Long studentId,
        String studentCode,
        String attendanceId,
        String studentName,
        List<BatchStudentExamMarkResponse> marks
) {
}
