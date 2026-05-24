INSERT INTO states (id, name, code, created_at, updated_at)
VALUES ('11111111-1111-1111-1111-111111111111', 'Sample State', 'SS', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO universities (id, state_id, name, code, address, created_at, updated_at)
VALUES (
    '22222222-2222-2222-2222-222222222222',
    '11111111-1111-1111-1111-111111111111',
    'Sample State University',
    'SSU001',
    'Capital City, Sample State',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

INSERT INTO colleges (id, university_id, name, code, address, created_at, updated_at)
VALUES (
    '33333333-3333-3333-3333-333333333333',
    '22222222-2222-2222-2222-222222222222',
    'Government Engineering College',
    'GEC001',
    'Central Campus Road',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

INSERT INTO departments (id, college_id, name, code, created_at, updated_at)
VALUES
    ('44444444-4444-4444-4444-444444444441', '33333333-3333-3333-3333-333333333333', 'Computer Science', 'CSE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('44444444-4444-4444-4444-444444444442', '33333333-3333-3333-3333-333333333333', 'Electronics', 'ECE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO app_users (id, full_name, email, password_hash, role, status, state_id, university_id, college_id, created_at, updated_at)
VALUES
    (
        '55555555-5555-5555-5555-555555555551',
        'System Super Admin',
        'admin@efs.local',
        '$2a$10$GhDrqsDGxuEdrgh0KMcrmuv4FjRxEitE01RkWwGGgTDETmyTeCIr6',
        'SUPER_ADMIN',
        'ACTIVE',
        '11111111-1111-1111-1111-111111111111',
        '22222222-2222-2222-2222-222222222222',
        '33333333-3333-3333-3333-333333333333',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        '55555555-5555-5555-5555-555555555552',
        'Sample Review Officer',
        'reviewer@efs.local',
        '$2a$10$GhDrqsDGxuEdrgh0KMcrmuv4FjRxEitE01RkWwGGgTDETmyTeCIr6',
        'REVIEW_OFFICER',
        'ACTIVE',
        '11111111-1111-1111-1111-111111111111',
        '22222222-2222-2222-2222-222222222222',
        '33333333-3333-3333-3333-333333333333',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        '55555555-5555-5555-5555-555555555553',
        'Dr. Anil Kumar',
        'teacher@efs.local',
        '$2a$10$GhDrqsDGxuEdrgh0KMcrmuv4FjRxEitE01RkWwGGgTDETmyTeCIr6',
        'TEACHER',
        'ACTIVE',
        '11111111-1111-1111-1111-111111111111',
        '22222222-2222-2222-2222-222222222222',
        '33333333-3333-3333-3333-333333333333',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    ),
    (
        '55555555-5555-5555-5555-555555555554',
        'Riya Sharma',
        'student@efs.local',
        '$2a$10$GhDrqsDGxuEdrgh0KMcrmuv4FjRxEitE01RkWwGGgTDETmyTeCIr6',
        'STUDENT',
        'ACTIVE',
        '11111111-1111-1111-1111-111111111111',
        '22222222-2222-2222-2222-222222222222',
        '33333333-3333-3333-3333-333333333333',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    );

INSERT INTO teachers (id, user_id, college_id, department_id, employee_code, designation, created_at, updated_at)
VALUES (
    '66666666-6666-6666-6666-666666666661',
    '55555555-5555-5555-5555-555555555553',
    '33333333-3333-3333-3333-333333333333',
    '44444444-4444-4444-4444-444444444441',
    'EMP1001',
    'Assistant Professor',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

INSERT INTO students (id, user_id, college_id, department_id, roll_number, semester, section, created_at, updated_at)
VALUES (
    '77777777-7777-7777-7777-777777777771',
    '55555555-5555-5555-5555-555555555554',
    '33333333-3333-3333-3333-333333333333',
    '44444444-4444-4444-4444-444444444441',
    'CSE2026001',
    6,
    'A',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

INSERT INTO subjects (id, department_id, name, code, semester, created_at, updated_at)
VALUES (
    '88888888-8888-8888-8888-888888888881',
    '44444444-4444-4444-4444-444444444441',
    'Database Management Systems',
    'CSE-DBMS-601',
    6,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

INSERT INTO student_enrollments (id, student_id, subject_id, created_at, updated_at)
VALUES (
    '99999999-9999-9999-9999-999999999991',
    '77777777-7777-7777-7777-777777777771',
    '88888888-8888-8888-8888-888888888881',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

INSERT INTO class_schedules (id, subject_id, teacher_id, college_id, section, room_number, scheduled_day, start_time, end_time, created_at, updated_at)
VALUES (
    'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1',
    '88888888-8888-8888-8888-888888888881',
    '66666666-6666-6666-6666-666666666661',
    '33333333-3333-3333-3333-333333333333',
    'A',
    'CSE-201',
    2,
    '10:00:00',
    '11:00:00',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

INSERT INTO attendance_records (id, class_schedule_id, student_id, class_date, status, created_at, updated_at)
VALUES
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbb001', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', '77777777-7777-7777-7777-777777777771', DATE '2026-05-01', 'PRESENT', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbb002', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', '77777777-7777-7777-7777-777777777771', DATE '2026-05-03', 'PRESENT', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbb003', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', '77777777-7777-7777-7777-777777777771', DATE '2026-05-05', 'PRESENT', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbb004', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', '77777777-7777-7777-7777-777777777771', DATE '2026-05-07', 'ABSENT', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
