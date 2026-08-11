package com.coachingerp.repository;

import com.coachingerp.entity.Exam;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<Exam> findByCreatedByTeacherIdOrderByExamDateDesc(Long teacherId);
    List<Exam> findByBatchIdOrderByExamDateAsc(Long batchId);
    List<Exam> findByBatchIdOrderByExamDateDesc(Long batchId);
    List<Exam> findTop5ByBatchIdInAndExamDateGreaterThanEqualOrderByExamDateAsc(List<Long> batchIds, LocalDate date);
    List<Exam> findByBatchIdInOrderByExamDateDesc(List<Long> batchIds);
}
