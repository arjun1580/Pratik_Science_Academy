package com.coachingerp.repository;

import com.coachingerp.entity.Student;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUserId(Long userId);
    Optional<Student> findByAttendanceId(String attendanceId);
    Optional<Student> findByStudentCode(String studentCode);
    List<Student> findByBatchId(Long batchId);
}
