package com.coachingerp.attendance;

import com.coachingerp.attendance.dto.AttendancePunchInRequest;
import com.coachingerp.attendance.dto.AttendancePunchOutRequest;
import com.coachingerp.attendance.dto.AttendanceReportResponse;
import com.coachingerp.attendance.dto.AttendanceResponse;
import com.coachingerp.attendance.dto.AttendanceUpdateRequest;
import com.coachingerp.entity.Student;
import com.coachingerp.entity.StudentAttendance;
import com.coachingerp.exception.BusinessException;
import com.coachingerp.notification.FirebaseNotificationService;
import com.coachingerp.repository.StudentAttendanceRepository;
import com.coachingerp.repository.StudentDeviceTokenRepository;
import com.coachingerp.service.EntityLookupService;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.List;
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

    private static final String STATUS_PRESENT = "PRESENT";
    private static final String STATUS_ABSENT = "ABSENT";
    private static final long MIN_PUNCH_OUT_GAP_MINUTES = 60;

    private final StudentAttendanceRepository attendanceRepository;
    private final StudentDeviceTokenRepository tokenRepository;
    private final EntityLookupService lookupService;
    private final FirebaseNotificationService notificationService;

    @Transactional
    public AttendanceResponse punchIn(AttendancePunchInRequest request) {
        Student student;
        StudentAttendance attendance = attendanceRepository.findByStudentIdAndAttendanceDate(request.studentId(), request.attendanceDate())
                .orElseGet(() -> {
                    Student createdStudent = lookupService.student(request.studentId());
                    StudentAttendance created = new StudentAttendance();
                    created.setStudent(createdStudent);
                    created.setAttendanceDate(request.attendanceDate());
                    return created;
                });
        student = attendance.getStudent() != null ? attendance.getStudent() : lookupService.student(request.studentId());

        if (attendance.getPunchInTime() != null && STATUS_PRESENT.equalsIgnoreCase(resolveStatus(attendance))) {
            throw new BusinessException("Attendance already marked for this student and date");
        }

        if (attendance.getStudent() == null) {
            attendance.setStudent(lookupService.student(request.studentId()));
        }
        attendance.setAttendanceDate(request.attendanceDate());
        attendance.setPunchInTime(request.punchInTime());
        attendance.setPunchOutTime(null);
        attendance.setRemarks(STATUS_PRESENT);
        StudentAttendance saved = attendanceRepository.save(attendance);
        notificationService.sendAttendancePunchIn(student, tokenRepository.findByStudentId(student.getId()));
        return toResponse(saved);
    }

    @Transactional
    public AttendanceResponse punchOut(AttendancePunchOutRequest request) {
        StudentAttendance attendance = attendanceRepository.findByStudentIdAndAttendanceDate(request.studentId(), request.attendanceDate())
                .orElseThrow(() -> new BusinessException("Attendance punch-in not found"));
        if (attendance.getPunchInTime() == null) {
            throw new BusinessException("Attendance punch-in not found");
        }
        if (!canMarkPunchOut(attendance.getPunchInTime(), request.punchOutTime())) {
            throw new BusinessException("Punch-out must be at least 60 minutes after punch-in");
        }
        attendance.setPunchOutTime(request.punchOutTime());
        attendance.setRemarks(STATUS_PRESENT);
        notificationService.sendAttendancePunchOut(attendance.getStudent(), tokenRepository.findByStudentId(attendance.getStudent().getId()));
        return toResponse(attendance);
    }

    @Transactional
    public AttendanceResponse recordBiometricPunch(Student student, LocalDateTime punchTime) {
        LocalDate attendanceDate = punchTime.toLocalDate();
        StudentAttendance attendance = attendanceRepository.findByStudentIdAndAttendanceDate(student.getId(), attendanceDate)
                .orElseGet(StudentAttendance::new);

        attendance.setStudent(student);
        attendance.setAttendanceDate(attendanceDate);

        // Scenario 1: No punch in recorded yet today -> Record as Punch In
        if (attendance.getPunchInTime() == null) {
            attendance.setPunchInTime(punchTime);
            attendance.setPunchOutTime(null);
            attendance.setRemarks(STATUS_PRESENT);
            StudentAttendance saved = attendanceRepository.save(attendance);
            notificationService.sendAttendancePunchIn(student, tokenRepository.findByStudentId(student.getId()));
            return toResponse(saved);
        }

        // Scenario 2: Student has punched in, but hasn't successfully punched out yet
        if (attendance.getPunchOutTime() == null) {
            long minutesElapsed = Duration.between(attendance.getPunchInTime(), punchTime).toMinutes();

            // Constraint: Must be at least 60 minutes after the Punch In time
            if (canMarkPunchOut(attendance.getPunchInTime(), punchTime)) {
                attendance.setPunchOutTime(punchTime);
                attendance.setRemarks(STATUS_PRESENT);
                attendanceRepository.save(attendance);
                notificationService.sendAttendancePunchOut(student, tokenRepository.findByStudentId(student.getId()));
            } else {
                // If it's less than 60 minutes, we ignore it safely and log it for verification
                org.slf4j.LoggerFactory.getLogger(AttendanceService.class)
                        .warn("Ignored punch out for student {} (ID: {}). Only {} minutes elapsed since Punch In.",
                                student.getFirstName(), student.getId(), minutesElapsed);
            }
        }

        return toResponse(attendance);
    }

    @Transactional
    public AttendanceResponse update(Long attendanceId, AttendanceUpdateRequest request) {
        StudentAttendance attendance = lookupService.attendance(attendanceId);
        attendance.setPunchInTime(request.punchInTime());
        attendance.setPunchOutTime(request.punchOutTime());
        attendance.setRemarks(request.remarks());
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
                resolveStatus(attendance)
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
                resolveStatus(attendance),
                attendance.getRemarks()
        );
    }

    private String resolveStatus(StudentAttendance attendance) {
        String status = attendance.getRemarks();
        if (status == null || status.isBlank()) {
            return attendance.getPunchInTime() == null ? STATUS_ABSENT : STATUS_PRESENT;
        }

        String normalized = status.trim().toUpperCase(Locale.ENGLISH);
        if (STATUS_PRESENT.equals(normalized) || STATUS_ABSENT.equals(normalized)) {
            return normalized;
        }

        return attendance.getPunchInTime() == null ? STATUS_ABSENT : STATUS_PRESENT;
    }

    private boolean canMarkPunchOut(LocalDateTime punchInTime, LocalDateTime punchOutTime) {
        return Duration.between(punchInTime, punchOutTime).toMinutes() >= MIN_PUNCH_OUT_GAP_MINUTES;
    }
}
