package com.coachingerp.repository;

import com.coachingerp.entity.StudentAttendance;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentAttendanceRepository extends JpaRepository<StudentAttendance, Long> {
    Optional<StudentAttendance> findByStudentIdAndAttendanceDate(Long studentId, LocalDate attendanceDate);
    List<StudentAttendance> findByStudentIdOrderByAttendanceDateDesc(Long studentId);
    Page<StudentAttendance> findAllByOrderByAttendanceDateDesc(Pageable pageable);
    Page<StudentAttendance> findByStudentIdOrderByAttendanceDateDesc(Long studentId, Pageable pageable);
    @Query("""
            select sa
            from StudentAttendance sa
            where sa.student.batch.id = :batchId
            order by sa.attendanceDate desc
            """)
    Page<StudentAttendance> findByBatchIdOrderByAttendanceDateDesc(@Param("batchId") Long batchId, Pageable pageable);
    long countByAttendanceDate(LocalDate attendanceDate);
    void deleteByStudentIdIn(List<Long> studentIds);
}
