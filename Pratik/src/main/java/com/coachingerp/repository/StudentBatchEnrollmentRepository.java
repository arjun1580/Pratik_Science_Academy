package com.coachingerp.repository;

import com.coachingerp.entity.StudentBatchEnrollment;
import com.coachingerp.entity.EnrollmentStatus;
import com.coachingerp.entity.Student;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface StudentBatchEnrollmentRepository extends JpaRepository<StudentBatchEnrollment, Long> {
    List<StudentBatchEnrollment> findByStudentId(Long studentId);
    List<StudentBatchEnrollment> findByBatchId(Long batchId);
    List<StudentBatchEnrollment> findByBatchIdAndStatus(Long batchId, EnrollmentStatus status);
    boolean existsByStudentIdAndBatchId(Long studentId, Long batchId);
    long countByBatchId(Long batchId);
    void deleteByStudentIdIn(List<Long> studentIds);

    @Query("""
            select distinct e.student
            from StudentBatchEnrollment e
            join e.student s
            join s.user u
            join e.batch b
            where e.status = com.coachingerp.entity.EnrollmentStatus.ACTIVE
              and b.active = true
              and u.active = true
            """)
    List<Student> findActiveStudentsForAttendance();
}
