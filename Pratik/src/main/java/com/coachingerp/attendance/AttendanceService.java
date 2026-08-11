package com.coachingerp.attendance;

import com.coachingerp.attendance.dto.AttendancePunchInRequest;
import com.coachingerp.attendance.dto.AttendancePunchOutRequest;
import com.coachingerp.attendance.dto.AttendanceReportResponse;
import com.coachingerp.attendance.dto.AttendanceResponse;
import com.coachingerp.attendance.dto.AttendanceUpdateRequest;
import com.coachingerp.entity.Student;
import com.coachingerp.entity.StudentAttendance;
import com.coachingerp.entity.Teacher;
import com.coachingerp.exception.BusinessException;
import com.coachingerp.notification.FirebaseNotificationService;
import com.coachingerp.repository.StudentAttendanceRepository;
import com.coachingerp.repository.StudentDeviceTokenRepository;
import com.coachingerp.repository.TeacherRepository;
import com.coachingerp.service.EntityLookupService;
import java.util.List;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final StudentAttendanceRepository attendanceRepository;
    private final StudentDeviceTokenRepository tokenRepository;
    private final TeacherRepository teacherRepository;
    private final EntityLookupService lookupService;
    private final FirebaseNotificationService notificationService;

    @Transactional
    public AttendanceResponse punchIn(Long teacherUserId, AttendancePunchInRequest request) {
        attendanceRepository.findByStudentIdAndAttendanceDate(request.studentId(), request.attendanceDate())
                .ifPresent(record -> {
                    throw new BusinessException("Attendance already marked for this student and date");
                });
        Student student = lookupService.student(request.studentId());
        Teacher teacher = lookupService.teacherByUserId(teacherUserId);
        StudentAttendance attendance = new StudentAttendance();
        attendance.setStudent(student);
        attendance.setAttendanceDate(request.attendanceDate());
        attendance.setPunchInTime(request.punchInTime());
        attendance.setRemarks(request.remarks());
        attendance.setMarkedByTeacher(teacher);
        StudentAttendance saved = attendanceRepository.save(attendance);
        notificationService.sendAttendancePunchIn(student, tokenRepository.findByStudentId(student.getId()));
        return toResponse(saved);
    }

    @Transactional
    public AttendanceResponse punchOut(Long teacherUserId, AttendancePunchOutRequest request) {
        StudentAttendance attendance = attendanceRepository.findByStudentIdAndAttendanceDate(request.studentId(), request.attendanceDate())
                .orElseThrow(() -> new BusinessException("Attendance punch-in not found"));
        attendance.setPunchOutTime(request.punchOutTime());
        attendance.setRemarks(request.remarks());
        attendance.setMarkedByTeacher(lookupService.teacherByUserId(teacherUserId));
        notificationService.sendAttendancePunchOut(attendance.getStudent(), tokenRepository.findByStudentId(attendance.getStudent().getId()));
        return toResponse(attendance);
    }

    @Transactional
    public AttendanceResponse recordBiometricPunch(Student student, LocalDateTime punchTime) {
        LocalDate attendanceDate = punchTime.toLocalDate();
        Teacher systemTeacher = teacherRepository.findByEmployeeCode("BOOTSTRAP-ADMIN")
                .orElseThrow(() -> new BusinessException("System teacher not found"));

        StudentAttendance attendance = attendanceRepository.findByStudentIdAndAttendanceDate(student.getId(), attendanceDate)
                .orElseGet(StudentAttendance::new);

        attendance.setStudent(student);
        attendance.setAttendanceDate(attendanceDate);
        attendance.setMarkedByTeacher(systemTeacher);

        // Scenario 1: No punch in recorded yet today -> Record as Punch In
        if (attendance.getPunchInTime() == null) {
            attendance.setPunchInTime(punchTime);
            attendance.setPunchOutTime(null);
            StudentAttendance saved = attendanceRepository.save(attendance);
            notificationService.sendAttendancePunchIn(student, tokenRepository.findByStudentId(student.getId()));
            return toResponse(saved);
        }

        // Scenario 2: Student has punched in, but hasn't successfully punched out yet
        if (attendance.getPunchOutTime() == null) {
            long minutesElapsed = java.time.Duration.between(attendance.getPunchInTime(), punchTime).toMinutes();

            // Constraint: Must be at least 90 minutes after the Punch In time
            if (minutesElapsed >= 90) {
                attendance.setPunchOutTime(punchTime);
                attendance.setMarkedByTeacher(systemTeacher);
                attendanceRepository.save(attendance);
                notificationService.sendAttendancePunchOut(student, tokenRepository.findByStudentId(student.getId()));
            } else {
                // If it's less than 90 minutes, we ignore it safely and log it for verification
                org.slf4j.LoggerFactory.getLogger(AttendanceService.class)
                        .warn("Ignored punch out for student {} (ID: {}). Only {} minutes elapsed since Punch In.",
                                student.getFirstName(), student.getId(), minutesElapsed);
            }
        }

        return toResponse(attendance);
    }

    @Transactional
    public AttendanceResponse update(Long attendanceId, Long teacherUserId, AttendanceUpdateRequest request) {
        StudentAttendance attendance = lookupService.attendance(attendanceId);
        attendance.setPunchInTime(request.punchInTime());
        attendance.setPunchOutTime(request.punchOutTime());
        attendance.setRemarks(request.remarks());
        attendance.setMarkedByTeacher(lookupService.teacherByUserId(teacherUserId));
        return toResponse(attendance);
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> studentAttendance(Long studentId) {
        return attendanceRepository.findByStudentIdOrderByAttendanceDateDesc(studentId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Page<AttendanceResponse> adminAttendance(Pageable pageable) {
        return attendanceRepository.findAllByOrderByAttendanceDateDesc(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<AttendanceResponse> adminAttendanceByStudent(Long studentId, Pageable pageable) {
        return attendanceRepository.findByStudentIdOrderByAttendanceDateDesc(studentId, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<AttendanceReportResponse> adminAttendanceReportByStudent(Long studentId, Pageable pageable) {
        return attendanceRepository.findByStudentIdOrderByAttendanceDateDesc(studentId, pageable).map(this::toReportResponse);
    }

    @Transactional(readOnly = true)
    public Page<AttendanceReportResponse> adminAttendanceReportByBatch(Long batchId, Pageable pageable) {
        return attendanceRepository.findByBatchIdOrderByAttendanceDateDesc(batchId, pageable).map(this::toReportResponse);
    }

    private AttendanceResponse toResponse(StudentAttendance attendance) {
        return new AttendanceResponse(
                attendance.getId(),
                attendance.getStudent().getId(),
                attendance.getStudent().getFirstName(),
                attendance.getAttendanceDate(),
                attendance.getPunchInTime(),
                attendance.getPunchOutTime(),
                attendance.getRemarks(),
                attendance.getMarkedByTeacher().getId()
        );
    }

    private AttendanceReportResponse toReportResponse(StudentAttendance attendance) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);
        return new AttendanceReportResponse(
                attendance.getId(),
                attendance.getStudent().getId(),
                attendance.getStudent().getFirstName(),
                attendance.getAttendanceDate(),
                attendance.getPunchInTime() == null ? null : attendance.getPunchInTime().toLocalTime().format(formatter),
                attendance.getPunchOutTime() == null ? null : attendance.getPunchOutTime().toLocalTime().format(formatter),
                "PRESENT",
                attendance.getRemarks()
        );
    }
}
