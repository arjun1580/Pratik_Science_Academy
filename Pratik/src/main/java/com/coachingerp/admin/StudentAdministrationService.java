package com.coachingerp.admin;

import com.coachingerp.entity.Role;
import com.coachingerp.entity.Student;
import com.coachingerp.entity.StudentFee;
import com.coachingerp.entity.users;
import com.coachingerp.repository.FeePaymentRepository;
import com.coachingerp.repository.RefreshTokenRepository;
import com.coachingerp.repository.StudentAttendanceRepository;
import com.coachingerp.repository.StudentBatchEnrollmentRepository;
import com.coachingerp.repository.StudentDeviceTokenRepository;
import com.coachingerp.repository.StudentExamMarkRepository;
import com.coachingerp.repository.StudentFeeRepository;
import com.coachingerp.repository.StudentRepository;
import com.coachingerp.repository.StudentPushTokenRepository;
import com.coachingerp.repository.UserRepository;
import com.coachingerp.service.EntityLookupService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentAdministrationService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final StudentAttendanceRepository attendanceRepository;
    private final StudentDeviceTokenRepository tokenRepository;
    private final StudentBatchEnrollmentRepository enrollmentRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final FeePaymentRepository feePaymentRepository;
    private final StudentExamMarkRepository examMarkRepository;
    private final StudentPushTokenRepository pushTokenRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final EntityLookupService lookupService;

    @Transactional
    public int deleteStudentData(Long studentId) {
        Student student = lookupService.student(studentId);
        deleteStudentRecord(student);
        return 1;
    }

    @Transactional
    public int deleteAllStudentData() {
        List<users> studentUsers = userRepository.findByRole(Role.STUDENT);
        if (studentUsers.isEmpty()) {
            return 0;
        }

        List<Long> userIds = studentUsers.stream().map(users::getId).toList();
        List<Long> studentIds = studentUsers.stream()
                .map(users::getStudent)
                .filter(java.util.Objects::nonNull)
                .map(student -> student.getId())
                .toList();

        if (studentIds.isEmpty()) {
            refreshTokenRepository.deleteByUserIdIn(userIds);
            userRepository.deleteAll(studentUsers);
            return 0;
        }

        List<Long> studentFeeIds = studentFeeRepository.findAllByStudentIdIn(studentIds).stream()
                .map(StudentFee::getId)
                .toList();

        deleteStudentDependencies(studentIds, studentFeeIds);
        refreshTokenRepository.deleteByUserIdIn(userIds);
        studentRepository.deleteAllById(studentIds);
        userRepository.deleteAll(studentUsers);
        return studentIds.size();
    }

    private void deleteStudentRecord(Student student) {
        users user = student.getUser();
        Long studentId = student.getId();
        Long userId = user.getId();
        List<Long> studentIds = List.of(studentId);
        List<Long> studentFeeIds = studentFeeRepository.findByStudentId(studentId).stream()
                .map(StudentFee::getId)
                .toList();

        deleteStudentDependencies(studentIds, studentFeeIds);
        refreshTokenRepository.deleteByUserIdIn(List.of(userId));
        studentRepository.delete(student);
        studentRepository.flush();
        userRepository.delete(user);
    }

    private void deleteStudentDependencies(List<Long> studentIds, List<Long> studentFeeIds) {
        if (!studentFeeIds.isEmpty()) {
            feePaymentRepository.deleteByStudentFeeIdIn(studentFeeIds);
        }
        attendanceRepository.deleteByStudentIdIn(studentIds);
        tokenRepository.deleteByStudentIdIn(studentIds);
        pushTokenRepository.deleteByStudentIdIn(studentIds);
        examMarkRepository.deleteByStudentIdIn(studentIds);
        enrollmentRepository.deleteByStudentIdIn(studentIds);
        studentFeeRepository.deleteByStudentIdIn(studentIds);
    }
}
