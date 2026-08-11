package com.coachingerp;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.coachingerp.entity.Batch;
import com.coachingerp.entity.DeviceType;
import com.coachingerp.entity.EnrollmentStatus;
import com.coachingerp.entity.Exam;
import com.coachingerp.entity.FeePayment;
import com.coachingerp.entity.Gender;
import com.coachingerp.entity.PaymentMethod;
import com.coachingerp.entity.RefreshToken;
import com.coachingerp.entity.Role;
import com.coachingerp.entity.Student;
import com.coachingerp.entity.StudentAttendance;
import com.coachingerp.entity.StudentBatchEnrollment;
import com.coachingerp.entity.StudentDeviceToken;
import com.coachingerp.entity.StudentExamMark;
import com.coachingerp.entity.StudentFee;
import com.coachingerp.entity.Teacher;
import com.coachingerp.entity.users;
import com.coachingerp.repository.ExamRepository;
import com.coachingerp.repository.FeePaymentRepository;
import com.coachingerp.repository.RefreshTokenRepository;
import com.coachingerp.repository.StudentAttendanceRepository;
import com.coachingerp.repository.StudentBatchEnrollmentRepository;
import com.coachingerp.repository.StudentDeviceTokenRepository;
import com.coachingerp.repository.StudentExamMarkRepository;
import com.coachingerp.repository.StudentFeeRepository;
import com.coachingerp.repository.StudentRepository;
import com.coachingerp.repository.BatchRepository;
import com.coachingerp.repository.TeacherRepository;
import com.coachingerp.repository.UserRepository;
import com.coachingerp.security.JwtService;
import com.coachingerp.security.UserPrincipal;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AdminMasterDataControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;
    @Autowired
    private StudentAttendanceRepository attendanceRepository;
    @Autowired
    private StudentBatchEnrollmentRepository enrollmentRepository;
    @Autowired
    private StudentDeviceTokenRepository deviceTokenRepository;
    @Autowired
    private StudentExamMarkRepository examMarkRepository;
    @Autowired
    private FeePaymentRepository feePaymentRepository;
    @Autowired
    private StudentFeeRepository studentFeeRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private BatchRepository batchRepository;
    @Autowired
    private TeacherRepository teacherRepository;
    @Autowired
    private ExamRepository examRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private JwtService jwtService;

    private Long studentId;
    private Long studentUserId;
    private Long batchId;
    private Long teacherId;
    private Long examId;
    private String adminToken;

    @BeforeEach
    void setUp() {
        try { feePaymentRepository.deleteAllInBatch(); } catch (Exception e) {}
        try { examMarkRepository.deleteAllInBatch(); } catch (Exception e) {}
        try { attendanceRepository.deleteAllInBatch(); } catch (Exception e) {}
        try { deviceTokenRepository.deleteAllInBatch(); } catch (Exception e) {}
        try { enrollmentRepository.deleteAllInBatch(); } catch (Exception e) {}
        try { studentFeeRepository.deleteAllInBatch(); } catch (Exception e) {}
        try { refreshTokenRepository.deleteAllInBatch(); } catch (Exception e) {}
        try { examRepository.deleteAllInBatch(); } catch (Exception e) {}
        try { teacherRepository.deleteAllInBatch(); } catch (Exception e) {}
        try { studentRepository.deleteAllInBatch(); } catch (Exception e) {}
        try { userRepository.deleteAllInBatch(); } catch (Exception e) {}
        try { batchRepository.deleteAllInBatch(); } catch (Exception e) {}

        users adminUser = new users();
        adminUser.setUsername("admin-delete@test.com");

        adminUser.setPassword("encoded");
        adminUser.setRole(Role.ADMIN);
        adminUser.setActive(true);
        adminUser = userRepository.save(adminUser);
        adminToken = jwtService.generateAccessToken(new UserPrincipal(
                adminUser.getId(),
                adminUser.getUsername(),
                adminUser.getPassword(),
                adminUser.getRole(),
                true
        ));

        users studentUser = new users();
        studentUser.setUsername("student-delete@test.com");

        studentUser.setPassword("encoded");
        studentUser.setRole(Role.STUDENT);
        studentUser.setActive(true);
        studentUser = userRepository.save(studentUser);
        studentUserId = studentUser.getId();

        Student student = new Student();
        student.setStudentCode("STU-DELETE-1");
        student.setAttendanceId("ATT-DELETE-1");
        student.setFirstName("Delete");
        student.setGender(Gender.MALE);
        student.setDateOfBirth(LocalDate.of(2005, 1, 1));
        student.setPhone("9999999999");
        student.setPhoneNumber2("8888888888");
        student.setAddress("Test Address");
        student.setAdmissionDate(LocalDate.of(2024, 1, 1));
        student.setFees(new BigDecimal("1000.00"));
        student.setUser(studentUser);

        Batch batch = new Batch();
        batch.setBatchCode("BATCH-DELETE-1");
        batch.setBatchName("Physics");
        batch.setDescription("Physics batch");
        batch.setDurationMonths(12);
        batch.setTotalFee(new BigDecimal("1000.00"));
        batch.setStartDate(LocalDate.of(2024, 1, 1));
        batch.setActive(true);
        batch = batchRepository.save(batch);
        batchId = batch.getId();

        student.setBatch(batch);
        student = studentRepository.save(student);
        studentId = student.getId();

        users teacherUser = new users();
        teacherUser.setUsername("teacher-delete@test.com");
        // email removed

        teacherUser.setPassword("encoded");
        teacherUser.setRole(Role.TEACHER);
        teacherUser.setActive(true);
        teacherUser = userRepository.save(teacherUser);

        Teacher teacher = new Teacher();
        teacher.setEmployeeCode("EMP-DELETE-1");
        teacher.setFirstName("Teach");
        teacher.setLastName("Er");
        teacher.setPhone("8888888888");
        teacher.setJoiningDate(LocalDate.of(2023, 1, 1));
        teacher.setUser(teacherUser);
        teacher = teacherRepository.save(teacher);
        teacherId = teacher.getId();

        StudentFee fee = new StudentFee();
        fee.setStudent(student);
        fee.setBatch(batch);
        fee.setTotalFee(new BigDecimal("1000.00"));
        fee = studentFeeRepository.save(fee);

        FeePayment payment = new FeePayment();
        payment.setStudentFee(fee);
        payment.setAmount(new BigDecimal("250.00"));
        payment.setPaymentDate(LocalDate.of(2024, 2, 1));
        payment.setPaymentMethod(PaymentMethod.CASH);
        feePaymentRepository.save(payment);

        StudentAttendance attendance = new StudentAttendance();
        attendance.setStudent(student);
        attendance.setAttendanceDate(LocalDate.of(2024, 2, 2));
        attendance.setPunchInTime(LocalDateTime.of(2024, 2, 2, 9, 0));
        attendance.setMarkedByTeacher(teacher);
        attendanceRepository.save(attendance);

        StudentDeviceToken token = new StudentDeviceToken();
        token.setStudent(student);
        token.setFcmToken("token-" + UUID.randomUUID());
        token.setDeviceType(DeviceType.ANDROID);
        deviceTokenRepository.save(token);

        StudentBatchEnrollment enrollment = new StudentBatchEnrollment();
        enrollment.setStudent(student);
        enrollment.setBatch(batch);
        enrollment.setEnrollmentDate(LocalDate.of(2024, 1, 15));
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollmentRepository.save(enrollment);

        Exam exam = new Exam();
        exam.setExamName("Midterm");
        exam.setExamDate(LocalDate.of(2024, 3, 1));
        exam.setBatch(batch);
        exam.setTotalMarks(100);
        exam.setCreatedByTeacher(teacher);
        exam = examRepository.save(exam);
        examId = exam.getId();

        StudentExamMark mark = new StudentExamMark();
        mark.setExam(exam);
        mark.setStudent(student);
        mark.setMarksObtained(new BigDecimal("78.50"));
        examMarkRepository.save(mark);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken("refresh-" + UUID.randomUUID());
        refreshToken.setUser(studentUser);
        refreshToken.setExpiresAt(LocalDateTime.now().plusDays(7));
        refreshToken.setRevoked(false);
        refreshTokenRepository.save(refreshToken);
    }

    @Test
    void deleteStudentRemovesStudentAndLinkedData() throws Exception {
        mockMvc.perform(delete("/api/admin/students/{studentId}", studentId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(1));

        org.junit.jupiter.api.Assertions.assertTrue(studentRepository.findById(studentId).isEmpty());
        org.junit.jupiter.api.Assertions.assertTrue(userRepository.findById(studentUserId).isEmpty());
        org.junit.jupiter.api.Assertions.assertTrue(studentFeeRepository.findByStudentId(studentId).isEmpty());
        org.junit.jupiter.api.Assertions.assertTrue(feePaymentRepository.findAll().isEmpty());
        org.junit.jupiter.api.Assertions.assertTrue(attendanceRepository.findByStudentIdOrderByAttendanceDateDesc(studentId).isEmpty());
        org.junit.jupiter.api.Assertions.assertTrue(deviceTokenRepository.findByStudentId(studentId).isEmpty());
        org.junit.jupiter.api.Assertions.assertTrue(enrollmentRepository.findByStudentId(studentId).isEmpty());
        org.junit.jupiter.api.Assertions.assertTrue(examMarkRepository.findByStudentIdOrderByCreatedAtDesc(studentId).isEmpty());
        org.junit.jupiter.api.Assertions.assertTrue(refreshTokenRepository.findAll().isEmpty());

        org.junit.jupiter.api.Assertions.assertTrue(batchRepository.findById(batchId).isPresent());
        org.junit.jupiter.api.Assertions.assertTrue(teacherRepository.findById(teacherId).isPresent());
        org.junit.jupiter.api.Assertions.assertTrue(examRepository.findById(examId).isPresent());
    }
}
