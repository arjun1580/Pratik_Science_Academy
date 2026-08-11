package com.coachingerp.dashboard;

import com.coachingerp.announcement.AnnouncementService;
import com.coachingerp.announcement.dto.AnnouncementResponse;
import com.coachingerp.admin.dto.StudentResponse;
import com.coachingerp.dashboard.dto.AdminDashboardResponse;
import com.coachingerp.dashboard.dto.AttendanceSummary;
import com.coachingerp.dashboard.dto.FeeSummary;
import com.coachingerp.dashboard.dto.StudentDashboardResponse;
import com.coachingerp.dashboard.dto.TeacherDashboardResponse;
import com.coachingerp.entity.Role;
import com.coachingerp.exam.ExamService;
import com.coachingerp.exam.dto.ExamResponse;
import com.coachingerp.exam.dto.StudentExamResultResponse;
import com.coachingerp.repository.AnnouncementRepository;
import com.coachingerp.repository.BatchRepository;
import com.coachingerp.repository.FeePaymentRepository;
import com.coachingerp.repository.StudentAttendanceRepository;
import com.coachingerp.repository.StudentFeeRepository;
import com.coachingerp.repository.StudentRepository;
import com.coachingerp.repository.TeacherRepository;
import com.coachingerp.repository.UserRepository;
import com.coachingerp.service.EntityLookupService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserRepository userRepository;
    private final BatchRepository batchRepository;
    private final FeePaymentRepository paymentRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final StudentAttendanceRepository attendanceRepository;
    private final AnnouncementService announcementService;
    private final ExamService examService;
    private final EntityLookupService lookupService;

    @Transactional(readOnly = true)
    public AdminDashboardResponse adminDashboard() {
        BigDecimal totalCollected = paymentRepository.sumAllPayments();
        BigDecimal totalAssigned = studentFeeRepository.findAll().stream()
                .map(fee -> fee.getTotalFee())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new AdminDashboardResponse(
                userRepository.countByRoleAndActiveTrue(Role.STUDENT),
                userRepository.countByRoleAndActiveTrue(Role.TEACHER),
                batchRepository.count(),
                totalCollected,
                totalAssigned.subtract(totalCollected),
                attendanceRepository.countByAttendanceDate(LocalDate.now())
        );
    }

    @Transactional(readOnly = true)
    public TeacherDashboardResponse teacherDashboard(Long userId) {
        long attendanceCount = attendanceRepository.countByAttendanceDate(LocalDate.now());
        List<ExamResponse> exams = examService.examsByTeacher(userId).stream().limit(5).toList();
        return new TeacherDashboardResponse(examService.assignedStudents(userId), attendanceCount, exams);
    }

    @Transactional(readOnly = true)
    public StudentDashboardResponse studentDashboard(Long userId) {
        Long studentId = lookupService.studentByUserId(userId).getId();
        var attendance = attendanceRepository.findByStudentIdOrderByAttendanceDateDesc(studentId);
        var fees = studentFeeRepository.findByStudentId(studentId);
        BigDecimal totalFee = fees.stream().map(fee -> fee.getTotalFee()).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal paidFee = paymentRepository.sumPaymentsByStudentId(studentId);
        List<AnnouncementResponse> announcements = announcementService.list(PageRequest.of(0, 5)).getContent();
        List<StudentExamResultResponse> results = examService.studentResults(studentId).stream().limit(5).toList();
        return new StudentDashboardResponse(
                new AttendanceSummary(attendance.size(), attendance.size()),
                new FeeSummary(totalFee, paidFee, totalFee.subtract(paidFee)),
                announcements,
                results
        );
    }

    @Transactional(readOnly = true)
    public StudentResponse studentProfile(Long userId) {
        var student = lookupService.studentByUserId(userId);
        return new StudentResponse(
                student.getId(),
                student.getStudentCode(),
                student.getAttendanceId(),
                student.getFirstName(),
                student.getGender(),
                student.getDateOfBirth(),
                student.getPhone(),
                student.getPhoneNumber2(),
                student.getAddress(),
                student.getAdmissionDate(),
                student.getFees(),
                student.getBatch() != null ? student.getBatch().getId() : null,
                student.getUser().isActive()
        );
    }
}
