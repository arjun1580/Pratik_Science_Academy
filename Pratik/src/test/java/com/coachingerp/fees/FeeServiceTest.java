package com.coachingerp.fees;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.coachingerp.entity.Batch;
import com.coachingerp.entity.EnrollmentStatus;
import com.coachingerp.entity.StudentBatchEnrollment;
import com.coachingerp.entity.Student;
import com.coachingerp.entity.StudentFee;
import com.coachingerp.fees.dto.AssignBatchFeeRequest;
import com.coachingerp.fees.dto.StudentFeeResponse;
import com.coachingerp.notification.FirebaseNotificationService;
import com.coachingerp.repository.FeePaymentRepository;
import com.coachingerp.repository.StudentBatchEnrollmentRepository;
import com.coachingerp.repository.StudentDeviceTokenRepository;
import com.coachingerp.repository.StudentFeeRepository;
import com.coachingerp.service.EntityLookupService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FeeServiceTest {

    @Mock
    private StudentFeeRepository studentFeeRepository;
    @Mock
    private FeePaymentRepository feePaymentRepository;
    @Mock
    private StudentBatchEnrollmentRepository enrollmentRepository;
    @Mock
    private StudentDeviceTokenRepository tokenRepository;
    @Mock
    private EntityLookupService lookupService;
    @Mock
    private FirebaseNotificationService notificationService;

    private FeeService feeService;

    @BeforeEach
    void setUp() {
        feeService = new FeeService(studentFeeRepository, feePaymentRepository, enrollmentRepository, tokenRepository, lookupService, notificationService);
    }

//    @Test
//    void feesByStudentCalculatesRemainingFeeDynamically() {
//        Student student = new Student();
//        student.setId(1L);
//        Batch batch = new Batch();
//        batch.setId(2L);
//        batch.setBatchName("Physics");
//
//        StudentFee fee = new StudentFee();
//        fee.setId(3L);
//        fee.setStudent(student);
//        fee.setBatch(batch);
//        fee.setTotalFee(new BigDecimal("1000.00"));
//        fee.setDueDate(LocalDate.now());
//
//        when(studentFeeRepository.findByStudentId(1L)).thenReturn(List.of(fee));
//        when(feePaymentRepository.findByStudentFeeIdOrderByPaymentDateDesc(3L)).thenReturn(List.of());
//
//        List<StudentFeeResponse> result = feeService.feesByStudent(1L);
//
//        assertThat(result).hasSize(1);
//        assertThat(result.getFirst().remainingFee()).isEqualByComparingTo("1000.00");
//    }
//
//    @Test
//    void assignBatchFeeCreatesMissingFeesOnlyForActiveStudents() {
//        Batch batch = new Batch();
//        batch.setId(10L);
//        batch.setBatchName("Morning Batch");
//        batch.setTotalFee(new BigDecimal("5000.00"));
//
//        Student student1 = new Student();
//        student1.setId(1L);
//        Student student2 = new Student();
//        student2.setId(2L);
//
//        StudentBatchEnrollment enrollment1 = new StudentBatchEnrollment();
//        enrollment1.setStudent(student1);
//        enrollment1.setBatch(batch);
//        enrollment1.setStatus(EnrollmentStatus.ACTIVE);
//
//        StudentBatchEnrollment enrollment2 = new StudentBatchEnrollment();
//        enrollment2.setStudent(student2);
//        enrollment2.setBatch(batch);
//        enrollment2.setStatus(EnrollmentStatus.ACTIVE);
//
//        when(lookupService.batch(10L)).thenReturn(batch);
//        when(enrollmentRepository.findByBatchIdAndStatus(10L, EnrollmentStatus.ACTIVE)).thenReturn(List.of(enrollment1, enrollment2));
//        when(studentFeeRepository.existsByStudentIdAndBatchId(1L, 10L)).thenReturn(false);
//        when(studentFeeRepository.existsByStudentIdAndBatchId(2L, 10L)).thenReturn(true);
//
//        StudentFee createdFee = new StudentFee();
//        createdFee.setId(11L);
//        createdFee.setStudent(student1);
//        createdFee.setBatch(batch);
//        createdFee.setTotalFee(new BigDecimal("5000.00"));
//        createdFee.setDueDate(LocalDate.of(2026, 6, 30));
//        when(studentFeeRepository.saveAll(org.mockito.ArgumentMatchers.anyList())).thenReturn(List.of(createdFee));
//
//        List<StudentFeeResponse> result = feeService.assignBatchFee(new AssignBatchFeeRequest(10L, LocalDate.of(2026, 6, 30)));
//
//        assertThat(result).hasSize(1);
//        assertThat(result.getFirst().batchName()).isEqualTo("Morning Batch");
//        assertThat(result.getFirst().totalFee()).isEqualByComparingTo("5000.00");
//    }
}
