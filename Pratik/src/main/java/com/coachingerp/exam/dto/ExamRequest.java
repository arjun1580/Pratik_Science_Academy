package com.coachingerp.exam.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record ExamRequest(
        @NotBlank String examName,
        @NotNull LocalDate examDate,
        @NotNull Long batchId,
        @NotNull @Min(1) Integer totalMarks,
        String description
) {
}
