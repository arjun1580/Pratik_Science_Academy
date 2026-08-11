package com.coachingerp.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.coachingerp.admin.dto.CreateStudentRequest;
import com.coachingerp.admin.dto.StudentCreatedResponse;
import com.coachingerp.admin.dto.UpdateStudentRequest;
import com.coachingerp.entity.Batch;
import com.coachingerp.entity.Gender;
import com.coachingerp.entity.Role;
import com.coachingerp.entity.Student;
import com.coachingerp.entity.users;
import com.coachingerp.fees.FeeService;
import com.coachingerp.repository.StudentBatchEnrollmentRepository;
import com.coachingerp.repository.StudentRepository;
import com.coachingerp.repository.TeacherRepository;
import com.coachingerp.repository.UserRepository;
import com.coachingerp.service.EntityLookupService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AdminMasterDataServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private TeacherRepository teacherRepository;
    @Mock
    private StudentBatchEnrollmentRepository enrollmentRepository;
    @Mock
    private FeeService feeService;
    @Mock
    private EntityLookupService lookupService;
    @Mock
    private PasswordEncoder passwordEncoder;

    private AdminMasterDataService service;

    @BeforeEach
    void setUp() {
        service = new AdminMasterDataService(
                userRepository,
                studentRepository,
                teacherRepository,
                enrollmentRepository,
                feeService,
                lookupService,
                passwordEncoder
        );
    }

    @Test
    void createStudentUsesAttendanceIdAsPassword() {
        Batch batch = new Batch();
        batch.setId(10L);

        users user = new users();
        Student student = new Student();
        student.setId(5L);
        student.setStudentCode("STU-1234");
        student.setAttendanceId("ATT-001");
        student.setUser(user);

        when(studentRepository.findByAttendanceId("ATT-001")).thenReturn(Optional.empty());
        when(userRepository.findByUsernameIgnoreCase("ATT-001")).thenReturn(Optional.empty());
        when(studentRepository.findByStudentCode(any())).thenReturn(Optional.empty());
        when(lookupService.batch(10L)).thenReturn(batch);
        when(passwordEncoder.encode("ATT-001")).thenReturn("encoded-att-001");
        when(userRepository.save(any(users.class))).thenAnswer(invocation -> {
            users savedUser = invocation.getArgument(0);
            savedUser.setId(20L);
            return savedUser;
        });
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> {
            Student savedStudent = invocation.getArgument(0);
            savedStudent.setId(5L);
            return savedStudent;
        });

        StudentCreatedResponse response = service.createStudent(new CreateStudentRequest(
                "Asha",
                "ATT-001",
                "9999999999",
                null,
                Gender.FEMALE,
                LocalDate.of(2024, 1, 15),
                new BigDecimal("12000"),
                10L
        ));

        assertThat(response.generatedPassword()).isEqualTo("ATT-001");
        assertThat(response.student().attendanceId()).isEqualTo("ATT-001");

        ArgumentCaptor<users> userCaptor = ArgumentCaptor.forClass(users.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().getPassword()).isEqualTo("encoded-att-001");
    }

    @Test
    void updateStudentSyncsPasswordWithAttendanceId() {
        users user = new users();
        user.setId(20L);
        user.setUsername("ATT-OLD");
        user.setPassword("encoded-old");
        user.setRole(Role.STUDENT);
        user.setActive(true);

        Student student = new Student();
        student.setId(5L);
        student.setStudentCode("STU-1234");
        student.setAttendanceId("ATT-OLD");
        student.setFirstName("Asha");
        student.setGender(Gender.FEMALE);
        student.setPhone("9999999999");
        student.setAdmissionDate(LocalDate.of(2024, 1, 15));
        student.setFees(new BigDecimal("12000"));
        student.setUser(user);

        Batch batch = new Batch();
        batch.setId(10L);

        when(studentRepository.findByAttendanceId("ATT-NEW")).thenReturn(Optional.empty());
        when(userRepository.findByUsernameIgnoreCase("ATT-NEW")).thenReturn(Optional.empty());
        when(lookupService.student(5L)).thenReturn(student);
        when(lookupService.batch(10L)).thenReturn(batch);
        when(passwordEncoder.encode("ATT-NEW")).thenReturn("encoded-att-new");

        service.updateStudent(5L, new UpdateStudentRequest(
                "Asha",
                "ATT-NEW",
                "9999999999",
                null,
                Gender.FEMALE,
                LocalDate.of(2024, 1, 15),
                new BigDecimal("12000"),
                10L,
                true
        ));

        assertThat(student.getUser().getUsername()).isEqualTo("ATT-NEW");
        assertThat(student.getUser().getPassword()).isEqualTo("encoded-att-new");
    }
}
