package com.coachingerp.repository;

import com.coachingerp.entity.StudentFee;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentFeeRepository extends JpaRepository<StudentFee, Long> {
    List<StudentFee> findByStudentId(Long studentId);
    List<StudentFee> findByBatchId(Long batchId);
    List<StudentFee> findAllByStudentIdIn(List<Long> studentIds);
    Optional<StudentFee> findFirstByStudentIdAndBatchId(Long studentId, Long batchId);
    boolean existsByStudentIdAndBatchId(Long studentId, Long batchId);
    void deleteByStudentIdIn(List<Long> studentIds);
}
