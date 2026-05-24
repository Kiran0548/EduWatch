INSERT INTO app_users (id, full_name, email, password_hash, role, status, state_id, university_id, college_id, created_at, updated_at)
VALUES (
    '55555555-5555-5555-5555-555555555555',
    'Government Engineering College Admin',
    'collegeadmin@efs.local',
    '$2a$10$GhDrqsDGxuEdrgh0KMcrmuv4FjRxEitE01RkWwGGgTDETmyTeCIr6',
    'COLLEGE_ADMIN',
    'ACTIVE',
    '11111111-1111-1111-1111-111111111111',
    '22222222-2222-2222-2222-222222222222',
    '33333333-3333-3333-3333-333333333333',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);
