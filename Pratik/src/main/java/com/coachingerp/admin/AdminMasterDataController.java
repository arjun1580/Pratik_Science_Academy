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
import com.coachingerp.common.dto.ApiResponse;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminMasterDataController {

    private final AdminMasterDataService adminMasterDataService;
    private final StudentAdministrationService studentAdministrationService;

    @PostMapping("/students")
    public ResponseEntity<ApiResponse<StudentCreatedResponse>> createStudent(@Valid @RequestBody CreateStudentRequest request) {
        return ok("Student created", adminMasterDataService.createStudent(request));
    }

    @PutMapping("/students/{studentId}")
    public ResponseEntity<ApiResponse<StudentResponse>> updateStudent(@PathVariable Long studentId,
                                                                      @Valid @RequestBody UpdateStudentRequest request) {
        return ok("Student updated", adminMasterDataService.updateStudent(studentId, request));
    }

    @GetMapping("/students")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> students() {
        return ok("Students fetched", adminMasterDataService.students());
    }

    @DeleteMapping("/students/{studentId}")
    public ResponseEntity<ApiResponse<Integer>> deleteStudent(@PathVariable Long studentId) {
        return ok("Student deleted", studentAdministrationService.deleteStudentData(studentId));
    }

    @DeleteMapping("/students/all-data")
    public ResponseEntity<ApiResponse<Integer>> deleteAllStudentData() {
        return ok("All student data deleted", studentAdministrationService.deleteAllStudentData());
    }

    @PostMapping("/teachers")
    public ResponseEntity<ApiResponse<TeacherResponse>> createTeacher(@Valid @RequestBody CreateTeacherRequest request) {
        return ok("Teacher created", adminMasterDataService.createTeacher(request));
    }

    @PutMapping("/teachers/{teacherId}")
    public ResponseEntity<ApiResponse<TeacherResponse>> updateTeacher(@PathVariable Long teacherId,
                                                                      @Valid @RequestBody UpdateTeacherRequest request) {
        return ok("Teacher updated", adminMasterDataService.updateTeacher(teacherId, request));
    }

    @GetMapping("/teachers")
    public ResponseEntity<ApiResponse<List<TeacherResponse>>> teachers() {
        return ok("Teachers fetched", adminMasterDataService.teachers());
    }

    @PostMapping("/enrollments")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> assignStudentToBatch(@Valid @RequestBody EnrollmentRequest request) {
        return ok("Student assigned to batch", adminMasterDataService.assignStudentToBatch(request));
    }

    @GetMapping("/students/{studentId}/enrollments")
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> studentEnrollments(@PathVariable Long studentId) {
        return ok("Enrollments fetched", adminMasterDataService.enrollmentsByStudent(studentId));
    }

    @GetMapping("/batches/{batchId}/students")
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> batchStudents(@PathVariable Long batchId) {
        return ok("Batch students fetched", adminMasterDataService.enrollmentsByBatch(batchId));
    }

    private <T> ResponseEntity<ApiResponse<T>> ok(String message, T data) {
        return ResponseEntity.ok(ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build());
    }
}
