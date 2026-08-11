package com.coachingerp.service;

import com.coachingerp.entity.Exam;
import com.coachingerp.entity.FeePayment;
import com.coachingerp.entity.Batch;
import com.coachingerp.entity.Student;
import com.coachingerp.entity.StudentAttendance;
import com.coachingerp.entity.StudentFee;
import com.coachingerp.entity.Teacher;
import com.coachingerp.entity.users;
import com.coachingerp.exception.ResourceNotFoundException;
import com.coachingerp.repository.ExamRepository;
import com.coachingerp.repository.FeePaymentRepository;
import com.coachingerp.repository.BatchRepository;
import com.coachingerp.repository.StudentAttendanceRepository;
import com.coachingerp.repository.StudentFeeRepository;
import com.coachingerp.repository.StudentRepository;
import com.coachingerp.repository.TeacherRepository;
import com.coachingerp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EntityLookupService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final BatchRepository batchRepository;
    private final StudentAttendanceRepository attendanceRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final FeePaymentRepository feePaymentRepository;
    private final ExamRepository examRepository;

    public users user(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public Student student(Long id) {
        return studentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Student not found"));
    }

    public Teacher teacher(Long id) {
        return teacherRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
    }

    public Teacher teacherByUserId(Long userId) {
        return teacherRepository.findByUserId(userId).orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
    }

    public Student studentByUserId(Long userId) {
        return studentRepository.findByUserId(userId).orElseThrow(() -> new ResourceNotFoundException("Student not found"));
    }

    public Batch batch(Long id) {
        return batchRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Batch not found"));
    }

    public StudentAttendance attendance(Long id) {
        return attendanceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Attendance not found"));
    }

    public StudentFee studentFee(Long id) {
        return studentFeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Student fee not found"));
    }

    public FeePayment feePayment(Long id) {
        return feePaymentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Fee payment not found"));
    }

    public Exam exam(Long id) {
        return examRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Exam not found"));
    }
}
