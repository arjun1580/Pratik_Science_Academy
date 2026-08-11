package com.coachingerp.admin;

import com.coachingerp.admin.dto.CreateStudentRequest;
import com.coachingerp.admin.dto.CreateTeacherRequest;
import com.coachingerp.admin.dto.EnrollmentRequest;
import com.coachingerp.admin.dto.EnrollmentResponse;
import com.coachingerp.admin.dto.StudentCreatedResponse;
import com.coachingerp.admin.dto.StudentResponse;
import com.coachingerp.admin.dto.TeacherResponse;
import com.coachingerp.admin.dto.UpdateStudentRequest;
import com.coachingerp.admin.dto.UpdateTeacherRequest;
import com.coachingerp.fees.FeeService;
import com.coachingerp.fees.dto.AssignFeeRequest;
import com.coachingerp.entity.Batch;
import com.coachingerp.entity.EnrollmentStatus;
import com.coachingerp.entity.Role;
import com.coachingerp.entity.Student;
import com.coachingerp.entity.StudentBatchEnrollment;
import com.coachingerp.entity.Teacher;
import com.coachingerp.entity.users;
import com.coachingerp.exception.BusinessException;
import com.coachingerp.repository.StudentBatchEnrollmentRepository;
import com.coachingerp.repository.StudentRepository;
import com.coachingerp.repository.TeacherRepository;
import com.coachingerp.repository.UserRepository;
import com.coachingerp.service.EntityLookupService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminMasterDataService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final StudentBatchEnrollmentRepository enrollmentRepository;
    private final FeeService feeService;
    private final EntityLookupService lookupService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public StudentCreatedResponse createStudent(CreateStudentRequest request) {
        validateAttendanceIdAvailable(request.attendanceId(), null);

        String studentCode = generateStudentCode();
        validateUniqueUsername(request.attendanceId());

        users user = new users();
        user.setUsername(request.attendanceId());
        user.setPassword(passwordEncoder.encode(request.attendanceId()));
        user.setRole(Role.STUDENT);
        user.setActive(true);
        user = userRepository.save(user);

        Batch batch = lookupService.batch(request.batchId());

        Student student = new Student();
        student.setUser(user);
        student.setStudentCode(studentCode);
        student.setFirstName(request.firstName());
        student.setAttendanceId(request.attendanceId());
        student.setGender(request.gender());
        student.setPhone(request.phoneNumber1());
        student.setPhoneNumber2(request.phoneNumber2());
        student.setAdmissionDate(request.dateOfAdmission());
        student.setFees(request.fees());
        student.setBatch(batch);
        Student savedStudent = studentRepository.save(student);

        enrollmentRepository.save(createActiveEnrollment(savedStudent, batch, request.dateOfAdmission()));
        feeService.assignFee(new AssignFeeRequest(savedStudent.getId(), batch.getId(), request.fees(), null));
        return new StudentCreatedResponse(toStudentResponse(savedStudent), request.attendanceId());
    }

    @Transactional
    public StudentResponse updateStudent(Long studentId, UpdateStudentRequest request) {
        Student student = lookupService.student(studentId);
        validateAttendanceIdAvailable(request.attendanceId(), studentId);
        validateUniqueUsername(request.attendanceId(), student.getUser().getId());

        Batch batch = lookupService.batch(request.batchId());
        student.setFirstName(request.firstName());
        student.setAttendanceId(request.attendanceId());
        student.setGender(request.gender());
        student.setPhone(request.phoneNumber1());
        student.setPhoneNumber2(request.phoneNumber2());
        student.setAdmissionDate(request.dateOfAdmission());
        student.setFees(request.fees());
        student.setBatch(batch);
        student.getUser().setUsername(request.attendanceId());
        student.getUser().setPassword(passwordEncoder.encode(request.attendanceId()));

        student.getUser().setActive(request.active());
        return toStudentResponse(student);
    }

    @Transactional
    public TeacherResponse createTeacher(CreateTeacherRequest request) {

        teacherRepository.findByEmployeeCode(request.employeeCode()).ifPresent(teacher -> {
            throw new BusinessException("Employee code already exists");
        });

        users user = new users();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.TEACHER);
        user.setActive(true);
        user = userRepository.save(user);

        Teacher teacher = new Teacher();
        teacher.setUser(user);
        teacher.setEmployeeCode(request.employeeCode());
        teacher.setFirstName(request.firstName());
        teacher.setLastName(request.lastName());
        teacher.setPhone(request.phone());
        teacher.setQualification(request.qualification());
        teacher.setSpecialization(request.specialization());
        teacher.setJoiningDate(request.joiningDate());
        return toTeacherResponse(teacherRepository.save(teacher));
    }

    @Transactional
    public TeacherResponse updateTeacher(Long teacherId, UpdateTeacherRequest request) {
        Teacher teacher = lookupService.teacher(teacherId);
        teacher.setFirstName(request.firstName());
        teacher.setLastName(request.lastName());
        teacher.setPhone(request.phone());
        teacher.setQualification(request.qualification());
        teacher.setSpecialization(request.specialization());
        teacher.setJoiningDate(request.joiningDate());
        teacher.getUser().setActive(request.active());
        return toTeacherResponse(teacher);
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> students() {
        return studentRepository.findAll().stream().map(this::toStudentResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<TeacherResponse> teachers() {
        return teacherRepository.findAll().stream().map(this::toTeacherResponse).toList();
    }

    @Transactional
    public EnrollmentResponse assignStudentToBatch(EnrollmentRequest request) {
        Batch batch = lookupService.batch(request.batchId());
        Student student = lookupService.student(request.studentId());
        if (enrollmentRepository.existsByStudentIdAndBatchId(student.getId(), batch.getId())) {
            throw new BusinessException("Student is already enrolled in this batch");
        }
        student.setBatch(batch);
        student.setFees(batch.getTotalFee());
        StudentBatchEnrollment enrollment = new StudentBatchEnrollment();
        enrollment.setStudent(student);
        enrollment.setBatch(batch);
        enrollment.setEnrollmentDate(request.enrollmentDate());
        enrollment.setStatus(request.status());
        StudentBatchEnrollment savedEnrollment = enrollmentRepository.save(enrollment);
        if (request.status() == EnrollmentStatus.ACTIVE) {
            feeService.assignFee(new AssignFeeRequest(
                    savedEnrollment.getStudent().getId(),
                    batch.getId(),
                    batch.getTotalFee(),
                    batch.getEndDate()
            ));
        }
        return toEnrollmentResponse(savedEnrollment);
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> enrollmentsByStudent(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId).stream().map(this::toEnrollmentResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> enrollmentsByBatch(Long batchId) {
        lookupService.batch(batchId);
        return enrollmentRepository.findByBatchId(batchId).stream().map(this::toEnrollmentResponse).toList();
    }



    private void validateUniqueUsername(String username) {
        validateUniqueUsername(username, null);
    }

    private void validateUniqueUsername(String username, Long userId) {
        userRepository.findByUsernameIgnoreCase(username).ifPresent(user -> {
            if (userId == null || !user.getId().equals(userId)) {
                throw new BusinessException("Username already exists");
            }
        });
    }

    private void validateAttendanceIdAvailable(String attendanceId, Long studentId) {
        studentRepository.findByAttendanceId(attendanceId).ifPresent(existing -> {
            if (studentId == null || !existing.getId().equals(studentId)) {
                throw new BusinessException("Attendance id already exists");
            }
        });
    }

    private String generateStudentCode() {
        String studentCode;
        do {
            studentCode = "STU" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        } while (studentRepository.findByStudentCode(studentCode).isPresent());
        return studentCode;
    }

    private StudentBatchEnrollment createActiveEnrollment(Student student, Batch batch, java.time.LocalDate enrollmentDate) {
        StudentBatchEnrollment enrollment = new StudentBatchEnrollment();
        enrollment.setStudent(student);
        enrollment.setBatch(batch);
        enrollment.setEnrollmentDate(enrollmentDate);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        return enrollment;
    }

    private StudentResponse toStudentResponse(Student student) {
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

    private TeacherResponse toTeacherResponse(Teacher teacher) {
        return new TeacherResponse(
                teacher.getId(),

                teacher.getUser() != null ? teacher.getUser().getUsername() : null,
                teacher.getEmployeeCode(),
                teacher.getFirstName(),
                teacher.getLastName(),
                teacher.getPhone(),
                teacher.getQualification(),
                teacher.getSpecialization(),
                teacher.getJoiningDate(),
                teacher.getUser() != null && teacher.getUser().isActive()
        );
    }

    private EnrollmentResponse toEnrollmentResponse(StudentBatchEnrollment enrollment) {
        Batch batch = enrollment.getBatch();
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getStudent().getId(),
                enrollment.getStudent().getFirstName(),
                batch.getId(),
                batch.getBatchName(),
                enrollment.getEnrollmentDate(),
                enrollment.getStatus()
        );
    }
}
