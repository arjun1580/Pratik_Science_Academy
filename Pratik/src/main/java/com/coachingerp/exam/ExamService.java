package com.coachingerp.exam;

import com.coachingerp.entity.Batch;
import com.coachingerp.entity.Exam;
import com.coachingerp.entity.Student;
import com.coachingerp.entity.StudentBatchEnrollment;
import com.coachingerp.entity.StudentExamMark;
import com.coachingerp.entity.Teacher;
import com.coachingerp.exam.dto.ExamMarkRequest;
import com.coachingerp.exam.dto.ExamMarkUpdateRequest;
import com.coachingerp.exam.dto.ExamRequest;
import com.coachingerp.exam.dto.ExamResponse;
import com.coachingerp.exam.dto.BatchExamMarkResponse;
import com.coachingerp.exam.dto.BatchExamComparisonResponse;
import com.coachingerp.exam.dto.BatchExamSummaryResponse;
import com.coachingerp.exam.dto.BatchStudentComparisonResponse;
import com.coachingerp.exam.dto.BatchStudentExamMarkResponse;
import com.coachingerp.exam.dto.StudentExamResultResponse;
import com.coachingerp.notification.FirebaseNotificationService;
import com.coachingerp.repository.ExamRepository;
import com.coachingerp.repository.StudentBatchEnrollmentRepository;
import com.coachingerp.repository.StudentDeviceTokenRepository;
import com.coachingerp.repository.StudentExamMarkRepository;
import com.coachingerp.service.EntityLookupService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExamService {

    private final ExamRepository examRepository;
    private final StudentExamMarkRepository markRepository;
    private final StudentBatchEnrollmentRepository enrollmentRepository;
    private final StudentDeviceTokenRepository tokenRepository;
    private final EntityLookupService lookupService;
    private final FirebaseNotificationService notificationService;

    @Transactional
    public ExamResponse create(Long teacherUserId, ExamRequest request) {
        Teacher teacher = lookupService.teacherByUserId(teacherUserId);
        Exam exam = new Exam();
        exam.setExamName(request.examName());
        exam.setExamDate(request.examDate());
        exam.setBatch(lookupService.batch(request.batchId()));
        exam.setTotalMarks(request.totalMarks());
        exam.setDescription(request.description());
        exam.setCreatedByTeacher(teacher);
        Exam savedExam = examRepository.save(exam);
        seedZeroMarks(savedExam);
        return toResponse(savedExam);
    }

    @Transactional
    public ExamResponse update(Long examId, Long teacherUserId, ExamRequest request) {
        Exam exam = lookupService.exam(examId);
        exam.setExamName(request.examName());
        exam.setExamDate(request.examDate());
        exam.setBatch(lookupService.batch(request.batchId()));
        exam.setTotalMarks(request.totalMarks());
        exam.setDescription(request.description());
        exam.setCreatedByTeacher(lookupService.teacherByUserId(teacherUserId));
        return toResponse(exam);
    }

    @Transactional
    public void delete(Long examId) {
        markRepository.deleteByExamId(examId);
        examRepository.delete(lookupService.exam(examId));
    }

    @Transactional
    public StudentExamResultResponse uploadMarks(ExamMarkRequest request) {
        Exam exam = lookupService.exam(request.examId());
        Student student = lookupService.student(request.studentId());
        StudentExamMark mark = markRepository.findByExamIdAndStudentId(exam.getId(), student.getId()).orElseGet(StudentExamMark::new);
        mark.setExam(exam);
        mark.setStudent(student);
        mark.setMarksObtained(request.marksObtained());
        mark.setRemarks(request.remarks());
        StudentExamMark saved = markRepository.save(mark);
        notificationService.sendExamResultNotification(student, tokenRepository.findByStudentId(student.getId()));
        return toStudentResponse(saved);
    }

    @Transactional
    public StudentExamResultResponse updateMarks(Long markId, ExamMarkUpdateRequest request) {
        StudentExamMark mark = markRepository.findById(markId).orElseThrow();
        mark.setMarksObtained(request.marksObtained());
        mark.setRemarks(request.remarks());
        return toStudentResponse(mark);
    }

    @Transactional(readOnly = true)
    public List<ExamResponse> examsByTeacher(Long teacherUserId) {
        Teacher teacher = lookupService.teacherByUserId(teacherUserId);
        return examRepository.findByCreatedByTeacherIdOrderByExamDateDesc(teacher.getId()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ExamResponse examDetails(Long examId) {
        return toResponse(lookupService.exam(examId));
    }

    @Transactional(readOnly = true)
    public List<StudentExamResultResponse> studentResults(Long studentId) {
        return markRepository.findByStudentIdOrderByCreatedAtDesc(studentId).stream().map(this::toStudentResponse).toList();
    }

    @Transactional(readOnly = true)
    public StudentExamResultResponse studentResult(Long studentId, Long examId) {
        return toStudentResponse(markRepository.findByExamIdAndStudentId(examId, studentId).orElseThrow());
    }

    @Transactional(readOnly = true)
    public List<BatchExamMarkResponse> batchResults(Long batchId) {
        lookupService.batch(batchId);
        return markRepository.findAllByBatchId(batchId).stream().map(this::toBatchResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ExamResponse> examsByBatch(Long batchId) {
        lookupService.batch(batchId);
        return examRepository.findByBatchIdOrderByExamDateDesc(batchId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BatchExamComparisonResponse batchComparison(Long batchId) {
        Batch batch = lookupService.batch(batchId);
        List<Exam> exams = examRepository.findByBatchIdOrderByExamDateAsc(batchId);
        List<StudentBatchEnrollment> enrollments = enrollmentRepository.findByBatchId(batchId);
        List<StudentExamMark> marks = markRepository.findAllByBatchId(batchId);

        Map<Long, Map<Long, StudentExamMark>> marksByStudentId = marks.stream()
                .collect(Collectors.groupingBy(
                        mark -> mark.getStudent().getId(),
                        Collectors.toMap(mark -> mark.getExam().getId(), Function.identity(), (left, right) -> left, LinkedHashMap::new)
                ));

        List<BatchExamSummaryResponse> examSummaries = exams.stream()
                .map(exam -> new BatchExamSummaryResponse(
                        exam.getId(),
                        exam.getExamName(),
                        exam.getExamDate(),
                        exam.getTotalMarks()
                ))
                .toList();

        Map<Long, StudentBatchEnrollment> orderedEnrollments = enrollments.stream()
                .sorted((left, right) -> studentLabel(left.getStudent()).compareToIgnoreCase(studentLabel(right.getStudent())))
                .collect(Collectors.toMap(
                        enrollment -> enrollment.getStudent().getId(),
                        Function.identity(),
                        (left, right) -> left,
                        LinkedHashMap::new
                ));

        List<BatchStudentComparisonResponse> studentRows = orderedEnrollments.values().stream()
                .map(enrollment -> {
                    Student student = enrollment.getStudent();
                    Map<Long, StudentExamMark> studentMarks = marksByStudentId.getOrDefault(student.getId(), Map.<Long, StudentExamMark>of());
                    List<BatchStudentExamMarkResponse> examMarks = exams.stream()
                            .map(exam -> toComparisonMark(studentMarks.get(exam.getId()), exam))
                            .toList();
                    return new BatchStudentComparisonResponse(
                            student.getId(),
                            student.getStudentCode(),
                            student.getAttendanceId(),
                            studentLabel(student),
                            examMarks
                    );
                })
                .toList();

        return new BatchExamComparisonResponse(batch.getId(), batch.getBatchName(), examSummaries, studentRows);
    }

    @Transactional(readOnly = true)
    public List<BatchExamMarkResponse> examResults(Long examId) {
        Exam exam = lookupService.exam(examId);
        return markRepository.findByExamId(exam.getId()).stream().map(this::toBatchResponse).toList();
    }

    @Transactional(readOnly = true)
    public long assignedStudents(Long teacherUserId) {
        Teacher teacher = lookupService.teacherByUserId(teacherUserId);
        return examRepository.findByCreatedByTeacherIdOrderByExamDateDesc(teacher.getId()).stream()
                .map(exam -> exam.getBatch().getId())
                .distinct()
                .mapToLong(enrollmentRepository::countByBatchId)
                .sum();
    }

    @Transactional(readOnly = true)
    public List<ExamResponse> upcomingExamsForStudent(Long studentId) {
        List<Long> batchIds = enrollmentRepository.findByStudentId(studentId).stream()
                .map(StudentBatchEnrollment::getBatch)
                .map(Batch::getId)
                .distinct()
                .toList();
        if (batchIds.isEmpty()) {
            return List.of();
        }
        return examRepository.findTop5ByBatchIdInAndExamDateGreaterThanEqualOrderByExamDateAsc(batchIds, LocalDate.now())
                .stream().map(this::toResponse).toList();
    }

    private ExamResponse toResponse(Exam exam) {
        return new ExamResponse(
                exam.getId(),
                exam.getExamName(),
                exam.getExamDate(),
                exam.getBatch().getId(),
                exam.getBatch().getBatchName(),
                exam.getTotalMarks(),
                exam.getDescription(),
                exam.getCreatedByTeacher().getId()
        );
    }

    private void seedZeroMarks(Exam exam) {
        List<StudentBatchEnrollment> enrollments = enrollmentRepository.findByBatchId(exam.getBatch().getId());
        if (enrollments.isEmpty()) {
            return;
        }

        List<StudentExamMark> marks = new ArrayList<>(enrollments.size());
        for (StudentBatchEnrollment enrollment : enrollments) {
            StudentExamMark mark = new StudentExamMark();
            mark.setExam(exam);
            mark.setStudent(enrollment.getStudent());
            mark.setMarksObtained(BigDecimal.ZERO);
            marks.add(mark);
        }
        markRepository.saveAll(marks);
    }

    private StudentExamResultResponse toStudentResponse(StudentExamMark mark) {
        BigDecimal percentage = percentage(mark.getMarksObtained(), mark.getExam().getTotalMarks());
        return new StudentExamResultResponse(
                mark.getId(),
                mark.getExam().getId(),
                mark.getExam().getExamName(),
                mark.getExam().getExamDate(),
                mark.getExam().getTotalMarks(),
                mark.getMarksObtained(),
                percentage,
                mark.getRemarks()
        );
    }

    private BatchExamMarkResponse toBatchResponse(StudentExamMark mark) {
        BigDecimal percentage = percentage(mark.getMarksObtained(), mark.getExam().getTotalMarks());
        return new BatchExamMarkResponse(
                mark.getId(),
                mark.getExam().getBatch().getId(),
                mark.getExam().getBatch().getBatchName(),
                mark.getExam().getId(),
                mark.getExam().getExamName(),
                mark.getExam().getExamDate(),
                mark.getStudent().getId(),
                mark.getStudent().getFirstName(),
                mark.getExam().getTotalMarks(),
                mark.getMarksObtained(),
                percentage,
                mark.getRemarks()
        );
    }

    private BatchStudentExamMarkResponse toComparisonMark(StudentExamMark mark, Exam exam) {
        if (mark == null) {
            return new BatchStudentExamMarkResponse(exam.getId(), null, BigDecimal.ZERO, BigDecimal.ZERO, null);
        }
        return new BatchStudentExamMarkResponse(
                exam.getId(),
                mark.getId(),
                mark.getMarksObtained(),
                percentage(mark.getMarksObtained(), exam.getTotalMarks()),
                mark.getRemarks()
        );
    }

    private BigDecimal percentage(BigDecimal marksObtained, Integer totalMarks) {
        if (totalMarks == null || totalMarks == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return marksObtained.multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(totalMarks), 2, RoundingMode.HALF_UP);
    }

    private String studentLabel(Student student) {
        if (student.getAttendanceId() != null && !student.getAttendanceId().isBlank()) {
            return student.getAttendanceId();
        }
        return student.getFirstName();
    }
}
