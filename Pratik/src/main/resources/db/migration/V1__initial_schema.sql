create table users (
    id bigint not null auto_increment primary key,
    username varchar(120) not null unique,
    -- email column removed per client request
    password varchar(255) not null,
    role varchar(20) not null,
    is_active bit not null,
    last_login timestamp null,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp
);
create table teachers (
    id bigint not null auto_increment primary key,
    employee_code varchar(50) not null unique,
    first_name varchar(80) not null,
    last_name varchar(80) not null,
    phone varchar(20) not null,
    qualification varchar(120) null,
    specialization varchar(120) null,
    joining_date date not null,
    user_id bigint not null unique,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp,
    constraint fk_teachers_user foreign key (user_id) references users(id)
);
create table batches (
    id bigint not null auto_increment primary key,
    batch_code varchar(50) not null,
    batch_name varchar(80) not null unique,
    description varchar(500) null,
    duration_months int not null,
    total_fee decimal(12,2) not null,
    start_date date not null,
    end_date date null,
    is_active bit not null,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp,
    constraint uk_batches_code unique (batch_code)
);
create table students (
    id bigint not null auto_increment primary key,
    student_code varchar(50) not null unique,
    attendance_id varchar(50) not null unique,
    first_name varchar(80) not null,
    gender varchar(20) not null,
    date_of_birth date null,
    phone_number1 varchar(20) not null,
    phone_number2 varchar(20) null,
    address varchar(400) null,
    date_of_admission date not null,
    fees decimal(12,2) not null,
    batch_id bigint not null,
    user_id bigint not null unique,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp,
    constraint fk_students_batch foreign key (batch_id) references batches(id),
    constraint fk_students_user foreign key (user_id) references users(id)
);
create table student_batch_enrollment (
    id bigint not null auto_increment primary key,
    student_id bigint not null,
    batch_id bigint not null,
    enrollment_date date not null,
    status varchar(20) not null,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp,
    constraint uk_student_batch_enrollment_student_batch unique (student_id, batch_id),
    constraint fk_enrollment_student foreign key (student_id) references students(id),
    constraint fk_enrollment_batch foreign key (batch_id) references batches(id)
);
create table student_attendance (
    id bigint not null auto_increment primary key,
    student_id bigint not null,
    attendance_date date not null,
    punch_in_time timestamp null,
    punch_out_time timestamp null,
    remarks varchar(300) null,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp,
    constraint uk_student_attendance_student_date unique (student_id, attendance_date),
    constraint fk_attendance_student foreign key (student_id) references students(id)
);
create table student_device_token (
    id bigint not null auto_increment primary key,
    student_id bigint not null,
    fcm_token varchar(255) not null unique,
    device_type varchar(20) not null,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp,
    constraint fk_device_token_student foreign key (student_id) references students(id)
);
create table student_fee (
    id bigint not null auto_increment primary key,
    student_id bigint not null,
    batch_id bigint not null,
    total_fee decimal(12,2) not null,
    due_date date null,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp,
    constraint fk_fee_student foreign key (student_id) references students(id),
    constraint fk_fee_batch foreign key (batch_id) references batches(id)
);
create table fee_payment (
    id bigint not null auto_increment primary key,
    student_fee_id bigint not null,
    amount decimal(12,2) not null,
    payment_date date not null,
    payment_method varchar(30) not null,
    remarks varchar(300) null,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp,
    constraint fk_payment_student_fee foreign key (student_fee_id) references student_fee(id)
);
create table exam (
    id bigint not null auto_increment primary key,
    exam_name varchar(120) not null,
    exam_date date not null,
    batch_id bigint not null,
    total_marks int not null,
    description varchar(300) null,
    created_by_teacher_id bigint not null,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp,
    constraint fk_exam_batch foreign key (batch_id) references batches(id),
    constraint fk_exam_teacher foreign key (created_by_teacher_id) references teachers(id)
);
create table student_exam_marks (
    id bigint not null auto_increment primary key,
    exam_id bigint not null,
    student_id bigint not null,
    marks_obtained decimal(6,2) not null,
    remarks varchar(300) null,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp,
    constraint uk_student_exam_marks_exam_student unique (exam_id, student_id),
    constraint fk_marks_exam foreign key (exam_id) references exam(id),
    constraint fk_marks_student foreign key (student_id) references students(id)
);
create table announcement (
    id bigint not null auto_increment primary key,
    title varchar(150) not null,
    message varchar(1000) not null,
    created_by bigint not null,
    audience_type varchar(20) not null default 'ALL',
    audience_id bigint not null default 0,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp,
    constraint fk_announcement_user foreign key (created_by) references users(id)
);
create table student_push_token (
    id bigint not null auto_increment primary key,
    student_id bigint not null unique,
    fcm_token varchar(255) not null unique,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp,
    constraint fk_student_push_token_student foreign key (student_id) references students(id)
);
create table refresh_tokens (
    id bigint not null auto_increment primary key,
    token varchar(512) not null unique,
    user_id bigint not null,
    expires_at timestamp not null,
    revoked bit not null,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp,
    constraint fk_refresh_token_user foreign key (user_id) references users(id)
);
create table biometric_sync_state (
    id bigint not null auto_increment primary key,
    state_key varchar(100) not null unique,
    state_value varchar(255) not null,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp on update current_timestamp
);
create index idx_student_attendance_student_id on student_attendance(student_id);
create index idx_student_attendance_attendance_date on student_attendance(attendance_date);
create index idx_student_fee_student_id on student_fee(student_id);
create index idx_fee_payment_created_at on fee_payment(created_at);
create index idx_fee_payment_student_fee on fee_payment(student_fee_id);
create index idx_exam_batch_id on exam(batch_id);
create index idx_student_exam_marks_exam_id on student_exam_marks(exam_id);
create index idx_announcement_created_at on announcement(created_at);
create index idx_students_created_at on students(created_at);
create index idx_students_batch_id on students(batch_id);
create index idx_teachers_created_at on teachers(created_at);
create index idx_batches_created_at on batches(created_at);
