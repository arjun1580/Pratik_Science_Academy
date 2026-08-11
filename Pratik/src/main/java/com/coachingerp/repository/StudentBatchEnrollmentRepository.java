package com.coachingerp.repository;

import com.coachingerp.entity.StudentBatchEnrollment;
import com.coachingerp.entity.EnrollmentStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentBatchEnrollmentRepository extends JpaRepository<StudentBatchEnrollment, Long> {
    List<StudentBatchEnrollment> findByStudentId(Long studentId);
    List<StudentBatchEnrollment> findByBatchId(Long batchId);
    List<StudentBatchEnrollment> findByBatchIdAndStatus(Long batchId, EnrollmentStatus status);
    boolean existsByStudentIdAndBatchId(Long studentId, Long batchId);
    long countByBatchId(Long batchId);
    void deleteByStudentIdIn(List<Long> studentIds);
}
