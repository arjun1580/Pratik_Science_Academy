package com.coachingerp.fees;

import com.coachingerp.entity.Batch;
import com.coachingerp.entity.EnrollmentStatus;
import com.coachingerp.entity.FeePayment;
import com.coachingerp.entity.StudentBatchEnrollment;
import com.coachingerp.entity.Student;
import com.coachingerp.entity.StudentFee;
import com.coachingerp.exception.BusinessException;
import com.coachingerp.fees.dto.AssignBatchFeeRequest;
import com.coachingerp.fees.dto.BatchStudentFeeResponse;
import com.coachingerp.fees.dto.AssignFeeRequest;
import com.coachingerp.fees.dto.FeePaymentRequest;
import com.coachingerp.fees.dto.FeePaymentUpdateRequest;
import com.coachingerp.fees.dto.PaymentHistoryResponse;
import com.coachingerp.fees.dto.StudentFeeResponse;
import com.coachingerp.fees.dto.StudentFeeUpdateRequest;
import com.coachingerp.notification.FirebaseNotificationService;
import com.coachingerp.repository.FeePaymentRepository;
import com.coachingerp.repository.StudentBatchEnrollmentRepository;
import com.coachingerp.repository.StudentDeviceTokenRepository;
import com.coachingerp.repository.StudentFeeRepository;
import com.coachingerp.service.EntityLookupService;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FeeService {

    private final StudentFeeRepository studentFeeRepository;
    private final FeePaymentRepository feePaymentRepository;
    private final StudentBatchEnrollmentRepository enrollmentRepository;
    private final StudentDeviceTokenRepository tokenRepository;
    private final EntityLookupService lookupService;
    private final FirebaseNotificationService notificationService;

    @Transactional
    public StudentFeeResponse assignFee(AssignFeeRequest request) {
        Student student = lookupService.student(request.studentId());
        Batch batch = lookupService.batch(request.batchId());
        StudentFee studentFee = studentFeeRepository.findFirstByStudentIdAndBatchId(student.getId(), batch.getId())
                .orElseGet(StudentFee::new);
        studentFee.setStudent(student);
        studentFee.setBatch(batch);
        studentFee.setTotalFee(request.totalFee());
        studentFee.setDueDate(request.dueDate());
        return toResponse(studentFeeRepository.save(studentFee));
    }

    @Transactional
    public List<StudentFeeResponse> assignBatchFee(AssignBatchFeeRequest request) {
        Batch batch = lookupService.batch(request.batchId());
        List<StudentBatchEnrollment> enrollments = enrollmentRepository.findByBatchIdAndStatus(batch.getId(), EnrollmentStatus.ACTIVE);
        if (enrollments.isEmpty()) {
            throw new BusinessException("No active students found in batch");
        }

        List<StudentFee> fees = enrollments.stream()
                .map(StudentBatchEnrollment::getStudent)
                .filter(student -> !studentFeeRepository.existsByStudentIdAndBatchId(student.getId(), batch.getId()))
                .map(student -> {
                    StudentFee studentFee = new StudentFee();
                    studentFee.setStudent(student);
                    studentFee.setBatch(batch);
                    studentFee.setTotalFee(batch.getTotalFee());
                    studentFee.setDueDate(request.dueDate());
                    return studentFee;
                })
                .toList();

        return studentFeeRepository.saveAll(fees).stream().map(this::toResponse).toList();
    }

    @Transactional
    public StudentFeeResponse recordPayment(FeePaymentRequest request) {
        StudentFee studentFee = lookupService.studentFee(request.studentFeeId());
        FeePayment payment = new FeePayment();
        payment.setStudentFee(studentFee);
        payment.setAmount(request.amount());
        payment.setPaymentDate(request.paymentDate());
        payment.setPaymentMethod(request.paymentMethod());
        payment.setRemarks(request.remarks());
        feePaymentRepository.save(payment);
        StudentFeeResponse response = toResponse(studentFee);
        notificationService.sendPaymentNotification(studentFee.getStudent(),
                tokenRepository.findByStudentId(studentFee.getStudent().getId()),
                request.amount(),
                response.remainingFee());
        return response;
    }

    @Transactional
    public StudentFeeResponse updatePayment(Long paymentId, FeePaymentUpdateRequest request) {
        FeePayment payment = lookupService.feePayment(paymentId);
        payment.setAmount(request.amount());
        payment.setPaymentDate(request.paymentDate());
        payment.setPaymentMethod(request.paymentMethod());
        payment.setRemarks(request.remarks());
        return toResponse(payment.getStudentFee());
    }

    @Transactional
    public StudentFeeResponse updateStudentFee(Long studentFeeId, StudentFeeUpdateRequest request) {
        StudentFee studentFee = lookupService.studentFee(studentFeeId);
        studentFee.setBatch(lookupService.batch(request.batchId()));
        studentFee.setTotalFee(request.totalFee());
        studentFee.setDueDate(request.dueDate());
        return toResponse(studentFee);
    }

    @Transactional(readOnly = true)
    public List<StudentFeeResponse> feesByStudent(Long studentId) {
        return studentFeeRepository.findByStudentId(studentId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BatchStudentFeeResponse> feesByBatch(Long batchId) {
        Batch batch = lookupService.batch(batchId);
        return enrollmentRepository.findByBatchId(batchId).stream()
                .map(enrollment -> {
                    Student student = enrollment.getStudent();
                    return studentFeeRepository.findFirstByStudentIdAndBatchId(student.getId(), batchId)
                            .map(studentFee -> toBatchResponse(enrollment, studentFee))
                            .orElseGet(() -> new BatchStudentFeeResponse(
                                    enrollment.getId(),
                                    student.getId(),
                                    student.getStudentCode(),
                                    student.getFirstName(),
                                    enrollment.getStatus(),
                                    null,
                                    batch.getId(),
                                    batch.getBatchName(),
                                    null,
                                    null,
                                    null,
                                    null,
                                    List.of()
                            ));
                })
                .toList();
    }

    private StudentFeeResponse toResponse(StudentFee studentFee) {
        List<PaymentHistoryResponse> payments = feePaymentRepository.findByStudentFeeIdOrderByPaymentDateDesc(studentFee.getId()).stream()
                .map(payment -> new PaymentHistoryResponse(
                        payment.getId(),
                        payment.getAmount(),
                        payment.getPaymentDate(),
                        payment.getPaymentMethod(),
                        payment.getRemarks()
                )).toList();
        BigDecimal paid = payments.stream().map(PaymentHistoryResponse::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remaining = studentFee.getTotalFee().subtract(paid);
        if (remaining.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Paid amount exceeds total fee");
        }
        return new StudentFeeResponse(
                studentFee.getId(),
                studentFee.getBatch().getId(),
                studentFee.getBatch().getBatchName(),
                studentFee.getTotalFee(),
                paid,
                remaining,
                studentFee.getDueDate(),
                payments
        );
    }

    private BatchStudentFeeResponse toBatchResponse(StudentBatchEnrollment enrollment, StudentFee studentFee) {
        List<PaymentHistoryResponse> payments = feePaymentRepository.findByStudentFeeIdOrderByPaymentDateDesc(studentFee.getId()).stream()
                .map(payment -> new PaymentHistoryResponse(
                        payment.getId(),
                        payment.getAmount(),
                        payment.getPaymentDate(),
                        payment.getPaymentMethod(),
                        payment.getRemarks()
                )).toList();
        BigDecimal paid = payments.stream().map(PaymentHistoryResponse::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remaining = studentFee.getTotalFee().subtract(paid);
        if (remaining.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Paid amount exceeds total fee");
        }
        return new BatchStudentFeeResponse(
                enrollment.getId(),
                enrollment.getStudent().getId(),
                enrollment.getStudent().getStudentCode(),
                enrollment.getStudent().getFirstName(),
                enrollment.getStatus(),
                studentFee.getId(),
                studentFee.getBatch().getId(),
                studentFee.getBatch().getBatchName(),
                studentFee.getTotalFee(),
                paid,
                remaining,
                studentFee.getDueDate(),
                payments
        );
    }
}
