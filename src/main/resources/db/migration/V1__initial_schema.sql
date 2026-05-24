CREATE TABLE states (
    id UUID PRIMARY KEY,
    name VARCHAR(150) NOT NULL UNIQUE,
    code VARCHAR(50) UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE universities (
    id UUID PRIMARY KEY,
    state_id UUID NOT NULL REFERENCES states(id),
    name VARCHAR(200) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    address VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_university_state_name UNIQUE (state_id, name)
);

CREATE TABLE colleges (
    id UUID PRIMARY KEY,
    university_id UUID NOT NULL REFERENCES universities(id),
    name VARCHAR(200) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    address VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_college_university_name UNIQUE (university_id, name)
);

CREATE TABLE departments (
    id UUID PRIMARY KEY,
    college_id UUID NOT NULL REFERENCES colleges(id),
    name VARCHAR(150) NOT NULL,
    code VARCHAR(50),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_department_college_name UNIQUE (college_id, name)
);

CREATE TABLE app_users (
    id UUID PRIMARY KEY,
    full_name VARCHAR(200) NOT NULL,
    email VARCHAR(200) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    state_id UUID REFERENCES states(id),
    university_id UUID REFERENCES universities(id),
    college_id UUID REFERENCES colleges(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE teachers (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE REFERENCES app_users(id),
    college_id UUID NOT NULL REFERENCES colleges(id),
    department_id UUID NOT NULL REFERENCES departments(id),
    employee_code VARCHAR(50) NOT NULL UNIQUE,
    designation VARCHAR(150),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE students (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE REFERENCES app_users(id),
    college_id UUID NOT NULL REFERENCES colleges(id),
    department_id UUID NOT NULL REFERENCES departments(id),
    roll_number VARCHAR(50) NOT NULL UNIQUE,
    semester INTEGER NOT NULL,
    section VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE subjects (
    id UUID PRIMARY KEY,
    department_id UUID NOT NULL REFERENCES departments(id),
    name VARCHAR(200) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    semester INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_subject_department_name_semester UNIQUE (department_id, name, semester)
);

CREATE TABLE student_enrollments (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL REFERENCES students(id),
    subject_id UUID NOT NULL REFERENCES subjects(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_student_subject_enrollment UNIQUE (student_id, subject_id)
);

CREATE TABLE class_schedules (
    id UUID PRIMARY KEY,
    subject_id UUID NOT NULL REFERENCES subjects(id),
    teacher_id UUID NOT NULL REFERENCES teachers(id),
    college_id UUID NOT NULL REFERENCES colleges(id),
    section VARCHAR(50) NOT NULL,
    room_number VARCHAR(50),
    scheduled_day INTEGER NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE attendance_records (
    id UUID PRIMARY KEY,
    class_schedule_id UUID NOT NULL REFERENCES class_schedules(id),
    student_id UUID NOT NULL REFERENCES students(id),
    class_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_attendance_class_student_date UNIQUE (class_schedule_id, student_id, class_date)
);

CREATE TABLE complaints (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL REFERENCES students(id),
    teacher_id UUID NOT NULL REFERENCES teachers(id),
    subject_id UUID NOT NULL REFERENCES subjects(id),
    class_schedule_id UUID REFERENCES class_schedules(id),
    category VARCHAR(50) NOT NULL,
    complaint_text TEXT NOT NULL,
    anonymous_flag BOOLEAN NOT NULL DEFAULT TRUE,
    incident_date DATE NOT NULL,
    incident_time TIME,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE complaint_attachments (
    id UUID PRIMARY KEY,
    complaint_id UUID NOT NULL REFERENCES complaints(id),
    file_url VARCHAR(500) NOT NULL,
    file_name VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE complaint_status_history (
    id UUID PRIMARY KEY,
    complaint_id UUID NOT NULL REFERENCES complaints(id),
    status VARCHAR(50) NOT NULL,
    remarks TEXT,
    updated_by_id UUID NOT NULL REFERENCES app_users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE evidence_requests (
    id UUID PRIMARY KEY,
    complaint_id UUID NOT NULL REFERENCES complaints(id),
    requested_by_id UUID NOT NULL REFERENCES app_users(id),
    camera_location VARCHAR(255) NOT NULL,
    requested_start_time TIMESTAMP NOT NULL,
    requested_end_time TIMESTAMP NOT NULL,
    approval_status VARCHAR(30) NOT NULL,
    review_notes TEXT,
    reviewed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE camera_access_logs (
    id UUID PRIMARY KEY,
    evidence_request_id UUID NOT NULL REFERENCES evidence_requests(id),
    accessed_by_id UUID NOT NULL REFERENCES app_users(id),
    purpose VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE actions_taken (
    id UUID PRIMARY KEY,
    complaint_id UUID NOT NULL REFERENCES complaints(id),
    action_type VARCHAR(50) NOT NULL,
    description TEXT,
    approved_by_id UUID NOT NULL REFERENCES app_users(id),
    action_date TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_universities_state_id ON universities(state_id);
CREATE INDEX idx_colleges_university_id ON colleges(university_id);
CREATE INDEX idx_departments_college_id ON departments(college_id);
CREATE INDEX idx_app_users_role ON app_users(role);
CREATE INDEX idx_app_users_college_id ON app_users(college_id);
CREATE INDEX idx_teachers_college_id ON teachers(college_id);
CREATE INDEX idx_students_college_id ON students(college_id);
CREATE INDEX idx_subjects_department_id ON subjects(department_id);
CREATE INDEX idx_class_schedules_teacher_id ON class_schedules(teacher_id);
CREATE INDEX idx_class_schedules_subject_id ON class_schedules(subject_id);
CREATE INDEX idx_attendance_student_id ON attendance_records(student_id);
CREATE INDEX idx_complaints_teacher_id ON complaints(teacher_id);
CREATE INDEX idx_complaints_student_id ON complaints(student_id);
CREATE INDEX idx_complaints_status ON complaints(status);
CREATE INDEX idx_complaints_incident_date ON complaints(incident_date);
CREATE INDEX idx_status_history_complaint_id ON complaint_status_history(complaint_id);
CREATE INDEX idx_evidence_requests_complaint_id ON evidence_requests(complaint_id);
CREATE INDEX idx_camera_logs_evidence_request_id ON camera_access_logs(evidence_request_id);
CREATE INDEX idx_actions_taken_complaint_id ON actions_taken(complaint_id);
