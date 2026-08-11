package com.coachingerp.repository;

import com.coachingerp.entity.StudentExamMark;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentExamMarkRepository extends JpaRepository<StudentExamMark, Long> {
    List<StudentExamMark> findByExamId(Long examId);
    List<StudentExamMark> findByStudentIdOrderByCreatedAtDesc(Long studentId);
    Optional<StudentExamMark> findByExamIdAndStudentId(Long examId, Long studentId);
    @Query("""
            select m
            from StudentExamMark m
            join fetch m.exam e
            join fetch e.batch b
            join fetch m.student s
            where b.id = :batchId
            order by e.examDate desc, s.firstName asc
            """)
    List<StudentExamMark> findAllByBatchId(@Param("batchId") Long batchId);
    void deleteByExamId(Long examId);
    void deleteByStudentIdIn(List<Long> studentIds);
}
