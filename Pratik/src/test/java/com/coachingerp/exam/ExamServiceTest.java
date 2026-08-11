package com.coachingerp.exam;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.coachingerp.entity.Batch;
import com.coachingerp.entity.Exam;
import com.coachingerp.entity.Student;
import com.coachingerp.entity.StudentBatchEnrollment;
import com.coachingerp.entity.StudentExamMark;
import com.coachingerp.exam.dto.BatchExamComparisonResponse;
import com.coachingerp.notification.FirebaseNotificationService;
import com.coachingerp.repository.ExamRepository;
import com.coachingerp.repository.StudentBatchEnrollmentRepository;
import com.coachingerp.repository.StudentDeviceTokenRepository;
import com.coachingerp.repository.StudentExamMarkRepository;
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
class ExamServiceTest {

    @Mock
    private ExamRepository examRepository;
    @Mock
    private StudentExamMarkRepository markRepository;
    @Mock
    private StudentBatchEnrollmentRepository enrollmentRepository;
    @Mock
    private StudentDeviceTokenRepository tokenRepository;
    @Mock
    private EntityLookupService lookupService;
    @Mock
    private FirebaseNotificationService notificationService;

    private ExamService examService;

    @BeforeEach
    void setUp() {
        examService = new ExamService(examRepository, markRepository, enrollmentRepository, tokenRepository, lookupService, notificationService);
    }

//    @Test
//    void batchComparisonGroupsMarksByStudentAndExamOrder() {
//        Batch batch = new Batch();
//        batch.setId(1L);
//        batch.setBatchName("Physics");
//
//        Student student = new Student();
//        student.setId(11L);
//        student.setStudentCode("STU001");
//        student.setAttendanceId("ATT001");
//        student.setFirstName("ATT001");
//
//        StudentBatchEnrollment enrollment = new StudentBatchEnrollment();
//        enrollment.setStudent(student);
//        enrollment.setBatch(batch);
//
//        Exam firstExam = new Exam();
//        firstExam.setId(101L);
//        firstExam.setExamName("Unit Test 1");
//        firstExam.setExamDate(LocalDate.of(2026, 1, 10));
//        firstExam.setBatch(batch);
//        firstExam.setTotalMarks(100);
//
//        Exam secondExam = new Exam();
//        secondExam.setId(102L);
//        secondExam.setExamName("Unit Test 2");
//        secondExam.setExamDate(LocalDate.of(2026, 2, 10));
//        secondExam.setBatch(batch);
//        secondExam.setTotalMarks(100);
//
//        StudentExamMark firstMark = new StudentExamMark();
//        firstMark.setId(201L);
//        firstMark.setExam(firstExam);
//        firstMark.setStudent(student);
//        firstMark.setMarksObtained(new BigDecimal("80.00"));
//
//        StudentExamMark secondMark = new StudentExamMark();
//        secondMark.setId(202L);
//        secondMark.setExam(secondExam);
//        secondMark.setStudent(student);
//        secondMark.setMarksObtained(new BigDecimal("90.00"));
//
//        when(lookupService.batch(1L)).thenReturn(batch);
//        when(examRepository.findByBatchIdOrderByExamDateAsc(1L)).thenReturn(List.of(firstExam, secondExam));
//        when(enrollmentRepository.findByBatchId(1L)).thenReturn(List.of(enrollment));
//        when(markRepository.findAllByBatchId(1L)).thenReturn(List.of(firstMark, secondMark));
//
//        BatchExamComparisonResponse response = examService.batchComparison(1L);
//
//        assertThat(response.batchId()).isEqualTo(1L);
//        assertThat(response.exams()).hasSize(2);
//        assertThat(response.students()).hasSize(1);
//        assertThat(response.students().getFirst().marks()).extracting("marksObtained")
//                .containsExactly(new BigDecimal("80.00"), new BigDecimal("90.00"));
//    }
}
