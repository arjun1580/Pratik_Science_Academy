# Coaching ERP API Documentation

## Authentication

- `POST /api/auth/login`
- `POST /api/auth/refresh`
- `POST /api/auth/logout`

### Student Login

- `POST /api/auth/login`
- Purpose: authenticate a student, teacher, or admin user and return JWT tokens
- Auth: not required
- Request body: `LoginRequest`
- Response body: `ApiResponse<AuthResponse>`

`LoginRequest`
- `username` `String` required
- `password` `String` required

Note:
- For student accounts, `username` is the student's `attendanceId`
- The `studentCode` is a separate field and is not used for login
- Teacher/admin accounts can keep using their configured username, which is currently the email for teachers

`AuthResponse`
- `accessToken` `String`
- `refreshToken` `String`
- `tokenType` `String`
- `userId` `Long`
- `username` `String`
- `role` `Role` one of `ADMIN`, `TEACHER`, `STUDENT`

`ApiResponse<AuthResponse>`
- `success` `boolean`
- `message` `String`
- `data` `AuthResponse`
- `timestamp` `LocalDateTime`

Example request:
```json
{
  "username": "student@example.com",
  "password": "Password@123"
}
```

Example response:
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "userId": 15,
    "username": "student@example.com",
    "role": "STUDENT"
  },
  "timestamp": "2026-06-20T19:45:30.123"
}
```

## Attendance

- `POST /api/teacher/attendance/punch-in`
- `POST /api/teacher/attendance/punch-out`
- `PUT /api/teacher/attendance/{attendanceId}`
- `GET /api/teacher/attendance/student/{studentId}`
- `GET /api/admin/attendance`
- `GET /api/admin/attendance/student/{studentId}`
- `GET /api/student/attendance`
- `GET /api/student/attendance/history`

## Fees

- `POST /api/admin/fees/assign`
- `POST /api/admin/fees/assign/student`
- `POST /api/admin/fees/assign/batch`
- `POST /api/admin/fees/payment`
- `PUT /api/admin/fees/payment/{paymentId}`
- `PUT /api/admin/fees/{studentFeeId}`
- `GET /api/admin/fees/student/{studentId}`
- `GET /api/student/fees`

`POST /api/admin/fees/assign`
- Alias of `POST /api/admin/fees/assign/student`
- Purpose: assign or update fee for one student
- Request body: `AssignFeeRequest`
- Response DTO: `StudentFeeResponse`

`AssignFeeRequest`
- `studentId` `Long` required
- `batchId` `Long` required
- `totalFee` `BigDecimal` required
- `dueDate` `LocalDate` optional

Behavior:
- If a fee row already exists for the same student and batch, it is updated instead of creating a duplicate row
- This lets the admin change an individual student fee after the batch has already been assigned in bulk

`POST /api/admin/fees/assign/batch`
- Purpose: assign batch fee to all active students enrolled in the batch
- Request body: `AssignBatchFeeRequest`
- Response DTO: `List<StudentFeeResponse>`

`AssignBatchFeeRequest`
- `batchId` `Long` required
- `dueDate` `LocalDate` optional

Behavior:
- Uses the batch `totalFee` as the fee amount for each student
- Creates fee rows only for active enrolled students who do not already have a fee row for that batch
- Existing individual overrides are left untouched

Note:
- In the normal app flow, you usually do not need to call this manually because active enrollment creates the student fee automatically from the batch fee

`StudentFeeResponse`
- `studentFeeId` `Long`
- `batchId` `Long`
- `batchName` `String`
- `totalFee` `BigDecimal`
- `paidFee` `BigDecimal`
- `remainingFee` `BigDecimal`
- `dueDate` `LocalDate`
- `paymentHistory` `List<PaymentHistoryResponse>`

`PaymentHistoryResponse`
- `paymentId` `Long`
- `amount` `BigDecimal`
- `paymentDate` `LocalDate`
- `paymentMethod` `PaymentMethod`
- `remarks` `String`

## Exams

- `POST /api/teacher/exams`
- `PUT /api/teacher/exams/{examId}`
- `DELETE /api/teacher/exams/{examId}`
- `POST /api/teacher/exams/marks`
- `PUT /api/teacher/exams/marks/{markId}`
- `GET /api/teacher/exams`
- `GET /api/teacher/exams/{examId}`
- `GET /api/student/exams`
- `GET /api/student/exams/{examId}`

### Create exam

- `POST /api/teacher/exams`
- Purpose: create a new exam for a batch
- Auth: `Authorization: Bearer <jwt>` with teacher or admin access
- Request body: `ExamRequest`

Request fields:
- `examName` `String` required
- `examDate` `LocalDate` required
- `batchId` `Long` required
- `totalMarks` `Integer` required, minimum `1`
- `description` `String` optional

Behavior:
- The logged-in teacher becomes the creator of the exam
- Admin users are allowed by the endpoint
- The bootstrap admin account is also created as a teacher profile so it can own exams
- The exam is linked to the selected batch
- The exam can later be updated or deleted by a teacher using the exam ID

Example request:
```json
{
  "examName": "Physics Unit Test 1",
  "examDate": "2026-07-10",
  "batchId": 12,
  "totalMarks": 100,
  "description": "Chapters 1 to 4"
}
```

Response body: `ApiResponse<ExamResponse>`

Response fields:
- `examId` `Long`
- `examName` `String`
- `examDate` `LocalDate`
- `batchId` `Long`
- `batchName` `String`
- `totalMarks` `Integer`
- `description` `String`
- `createdByTeacherId` `Long`

## Announcements

- `POST /api/admin/announcements`
- `PUT /api/admin/announcements/{id}`
- `DELETE /api/admin/announcements/{id}`
- `GET /api/admin/announcements`
- `GET /api/student/announcements`

## Dashboards

- `GET /api/admin/dashboard`
- `GET /api/teacher/dashboard`
- `GET /api/student/dashboard`

## Master Data

- `POST /api/admin/students`
- `PUT /api/admin/students/{studentId}`
- `GET /api/admin/students`
- `DELETE /api/admin/students/{studentId}`
- `DELETE /api/admin/students/all-data`
- `POST /api/admin/teachers`
- `PUT /api/admin/teachers/{teacherId}`
- `GET /api/admin/teachers`
- `POST /api/admin/enrollments`
- `GET /api/admin/students/{studentId}/enrollments`
- `GET /api/admin/batches/{batchId}/students`
- `POST /api/admin/batches`
- `PUT /api/admin/batches/{batchId}`
- `DELETE /api/admin/batches/{batchId}`
- `GET /api/admin/batches`

### Flutter app contract

All API responses use:

```json
{
  "success": true,
  "message": "Human readable message",
  "data": {},
  "timestamp": "2026-06-12T22:00:00"
}
```

Use `ApiResponse<T>` in the Flutter client and parse `data` as the specific DTO for the endpoint.

#### Student APIs

- `POST /api/admin/students`
- `PUT /api/admin/students/{studentId}`
- `GET /api/admin/students`
- `DELETE /api/admin/students/{studentId}`
- `DELETE /api/admin/students/all-data`
- `GET /api/admin/students/{studentId}/enrollments`

`POST /api/admin/students`
- Request DTO: `CreateStudentRequest`
- Response DTO: `StudentCreatedResponse`

`CreateStudentRequest`
- `email` `String` required, valid email
- `firstName` `String` required
- `gender` `Gender` required, one of `MALE`, `FEMALE`, `OTHER`
- `dateOfBirth` `LocalDate` optional
- `phone` `String` required
- `address` `String` optional
- `admissionDate` `LocalDate` required

`StudentCreatedResponse`
- `student` `StudentResponse`
- `generatedPassword` `String` — for students, this is now the `attendanceId`

`PUT /api/admin/students/{studentId}`
- Request DTO: `UpdateStudentRequest`
- Response DTO: `StudentResponse`

`UpdateStudentRequest`
- `firstName` `String` required
- `gender` `Gender` required
- `dateOfBirth` `LocalDate` optional
- `phone` `String` required
- `address` `String` optional
- `admissionDate` `LocalDate` required
- `active` `boolean` required

`StudentResponse`
- `id` `Long`
- `email` `String`
- `studentCode` `String`
- `firstName` `String`
- `gender` `Gender`
- `dateOfBirth` `LocalDate`
- `phone` `String`
- `address` `String`
- `admissionDate` `LocalDate`
- `active` `boolean`

`GET /api/admin/students`
- Response DTO: `List<StudentResponse>`

`DELETE /api/admin/students/{studentId}`
- Response DTO: `Integer`
- Returns `1` when the student is deleted
- Deletes the student row, linked user row, refresh tokens, enrollments, attendance, student fees, fee payments, exam marks, and device tokens

`DELETE /api/admin/students/all-data`
- Response DTO: `Integer`
- Returns the number of deleted students
- Deletes every student and all linked records

`GET /api/admin/students/{studentId}/enrollments`
- Response DTO: `List<EnrollmentResponse>`

#### Enrollment DTOs

`EnrollmentRequest`
- `studentId` `Long` required
- `batchId` `Long` required
- `enrollmentDate` `LocalDate` required
- `status` `EnrollmentStatus` required, one of `ACTIVE`, `COMPLETED`, `CANCELLED`

Behavior:
- If the enrollment is created with `status = ACTIVE`, the system automatically creates or updates the student fee row for that batch using the batch `totalFee`
- This is the main path your app should rely on after creating a new batch

`EnrollmentResponse`
- `id` `Long`
- `studentId` `Long`
- `studentName` `String`
- `batchId` `Long`
- `batchName` `String`
- `enrollmentDate` `LocalDate`
- `status` `EnrollmentStatus`

#### Teacher APIs

- `POST /api/admin/teachers`
- `PUT /api/admin/teachers/{teacherId}`
- `GET /api/admin/teachers`

`CreateTeacherRequest`
- `email` `String` required, valid email
- `password` `String` required
- `employeeCode` `String` required
- `firstName` `String` required
- `lastName` `String` required
- `phone` `String` required
- `qualification` `String` optional
- `specialization` `String` optional
- `joiningDate` `LocalDate` required

`TeacherResponse`
- `id` `Long`
- `email` `String`
- `employeeCode` `String`
- `firstName` `String`
- `lastName` `String`
- `phone` `String`
- `qualification` `String`
- `specialization` `String`
- `joiningDate` `LocalDate`
- `active` `boolean`

#### Batch APIs

- `POST /api/admin/batches`
- `PUT /api/admin/batches/{batchId}`
- `DELETE /api/admin/batches/{batchId}`
- `GET /api/admin/batches`
- `GET /api/admin/batches/{batchId}/students`

`BatchRequest`
- `batchCode` `String` required, unique
- `batchName` `String` required
- `description` `String` optional
- `durationMonths` `Integer` required, minimum `1`
- `totalFee` `BigDecimal` required
- `startDate` `LocalDate` required
- `endDate` `LocalDate` optional
- `active` `boolean` required

`BatchResponse`
- `id` `Long`
- `batchCode` `String`
- `batchName` `String`
- `description` `String`
- `durationMonths` `Integer`
- `totalFee` `BigDecimal`
- `startDate` `LocalDate`
- `endDate` `LocalDate`
- `active` `boolean`

### Get students enrolled in a batch

- `GET /api/admin/batches/{batchId}/students`
- Purpose: fetch all students enrolled in a particular batch
- Auth: `Authorization: Bearer <jwt>` with admin access
- Path parameter:
  - `batchId` `Long` required

Response body: `ApiResponse<List<EnrollmentResponse>>`

Response item fields:
- `id` `Long`
- `studentId` `Long`
- `studentName` `String`
- `batchId` `Long`
- `batchName` `String`
- `enrollmentDate` `LocalDate`
- `status` `EnrollmentStatus`

Behavior:
- Returns every enrollment record for the batch
- Use this to show the student list for a batch in the app
- If the batch does not exist, the API returns a not-found error

### Create batch

- `POST /api/admin/batches`
- Purpose: create a new batch with its fee configured in the same request
- Auth: `Authorization: Bearer <jwt>` with admin access
- Request body: `BatchRequest`

Request fields:
- `batchCode` `String` required, unique
- `batchName` `String` required, unique
- `description` `String` optional
- `durationMonths` `Integer` required
- `totalFee` `BigDecimal` required, must be zero or positive
- `startDate` `LocalDate` required
- `endDate` `LocalDate` optional
- `active` `boolean` optional, defaults to `false` if not supplied in JSON

Behavior:
- `totalFee` is stored on the batch when it is created
- No separate batch-fee setup call is needed
- When a student is later enrolled as `ACTIVE` into this batch, the system creates the student fee row automatically from this amount

Example request:
```json
{
  "batchCode": "BATCH-001",
  "batchName": "Morning Batch 1",
  "description": "Weekday morning batch",
  "durationMonths": 12,
  "totalFee": 45000,
  "startDate": "2026-06-15",
  "endDate": "2026-12-15",
  "active": true
}
```

Response body: `ApiResponse<BatchResponse>`

Response fields:
- `id` `Long`
- `batchCode` `String`
- `batchName` `String`
- `description` `String`
- `durationMonths` `Integer`
- `totalFee` `BigDecimal`
- `startDate` `LocalDate`
- `endDate` `LocalDate`
- `active` `boolean`

Example response:
```json
{
  "success": true,
  "message": "Batch created",
  "data": {
    "id": 10,
    "batchCode": "BATCH-001",
    "batchName": "Morning Batch 1",
    "description": "Weekday morning batch",
    "durationMonths": 12,
    "totalFee": 45000,
    "startDate": "2026-06-15",
    "endDate": "2026-12-15",
    "active": true
  },
  "timestamp": "2026-06-12T22:00:00"
}
```

Validation and behavior:
- `batchName` must be unique, otherwise the service throws `Batch name already exists`
- `batchCode` must be unique, otherwise the service throws `Batch code already exists`
- The endpoint saves the batch and returns the persisted batch data

### Student onboarding rule

- Admin enters only student details in `POST /api/admin/students`
- Backend auto-generates the first login password as `{firstName + students.id}`
- Example: if first name is `Rahul` and generated primary key is `15`, password becomes `Rahul15`

### Delete student

- `DELETE /api/admin/students/{studentId}`
- Purpose: delete one student and all data linked to that student
- Auth: `Authorization: Bearer <jwt>` with admin access
- Path parameter:
  - `studentId` `Long` required

Response body: `ApiResponse<Integer>`

Response value:
- `1` when the student is deleted successfully

Side effects:
- Deletes the student profile
- Deletes the linked `users` row
- Deletes refresh tokens for that user
- Deletes attendance records
- Deletes device tokens
- Deletes batch enrollments
- Deletes student fee records
- Deletes fee payments linked to those fees
- Deletes exam marks

Example response:
```json
{
  "success": true,
  "message": "Student deleted",
  "data": 1,
  "timestamp": "2026-06-13T10:00:00"
}
```

### Bulk student deletion

- `DELETE /api/admin/students/all-data` deletes all student-linked records in one operation
- `DELETE /api/admin/students/{studentId}` deletes one student and all records linked to that student
- This removes student profiles, student users, refresh tokens, batch enrollments, attendance, fees, fee payments, exam marks, and device tokens

## Student Device Tokens

- `POST /api/student/device-token`

## Security

- All non-auth endpoints require `Authorization: Bearer <jwt>`
- Roles are enforced through Spring Security method authorization
- Swagger UI is available at `/swagger-ui.html`
