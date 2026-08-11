package com.coachingerp;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.coachingerp.entity.Batch;
import com.coachingerp.entity.Gender;
import com.coachingerp.entity.Role;
import com.coachingerp.entity.Student;
import com.coachingerp.entity.StudentFee;
import com.coachingerp.entity.users;
import com.coachingerp.repository.BatchRepository;
import com.coachingerp.repository.ExamRepository;
import com.coachingerp.repository.RefreshTokenRepository;
import com.coachingerp.repository.StudentFeeRepository;
import com.coachingerp.repository.StudentRepository;
import com.coachingerp.repository.TeacherRepository;
import com.coachingerp.repository.UserRepository;
import com.coachingerp.security.JwtService;
import com.coachingerp.security.UserPrincipal;
import java.math.BigDecimal;
import java.time.LocalDate;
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
class StudentFeeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private BatchRepository batchRepository;
    @Autowired
    private ExamRepository examRepository;
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;
    @Autowired
    private StudentFeeRepository studentFeeRepository;
    @Autowired
    private TeacherRepository teacherRepository;
    @Autowired
    private JwtService jwtService;

    private String token;

    @BeforeEach
    void setUp() {
        try { studentFeeRepository.deleteAllInBatch(); } catch (Exception e) {}
        try { studentRepository.deleteAllInBatch(); } catch (Exception e) {}
        try { examRepository.deleteAllInBatch(); } catch (Exception e) {}
        try { teacherRepository.deleteAllInBatch(); } catch (Exception e) {}
        try { refreshTokenRepository.deleteAllInBatch(); } catch (Exception e) {}
        try { userRepository.deleteAllInBatch(); } catch (Exception e) {}
        try { batchRepository.deleteAllInBatch(); } catch (Exception e) {}

        users user = new users();
        user.setUsername("ATT-001");
        // email removed

        user.setPassword("encoded");
        user.setRole(Role.STUDENT);
        user.setActive(true);
        user = userRepository.save(user);

        Student student = new Student();
        student.setStudentCode("STU-001");
        student.setAttendanceId("ATT-001");
        student.setFirstName("Test");
        student.setGender(Gender.MALE);
        student.setPhone("9999999999");
        student.setAdmissionDate(LocalDate.now());
        student.setUser(user);

        Batch batch = new Batch();
        batch.setBatchCode("BATCH-001");
        batch.setBatchName("Physics");
        batch.setDurationMonths(12);
        batch.setTotalFee(new BigDecimal("1000"));
        batch.setStartDate(LocalDate.now());
        batch.setActive(true);
        batch = batchRepository.save(batch);

        student.setBatch(batch);
        student.setFees(batch.getTotalFee());
        student = studentRepository.save(student);

        StudentFee fee = new StudentFee();
        fee.setStudent(student);
        fee.setBatch(batch);
        fee.setTotalFee(new BigDecimal("1000"));
        studentFeeRepository.save(fee);

        token = jwtService.generateAccessToken(new UserPrincipal(user.getId(), user.getUsername(), user.getPassword(), user.getRole(), true));
    }

    @Test
    void studentCanFetchFeeSummary() throws Exception {
        mockMvc.perform(get("/api/student/fees")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].batchName").value("Physics"))
                .andExpect(jsonPath("$.data[0].remainingFee").value(1000));
    }
}
