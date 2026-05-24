CREATE TABLE classrooms (
    id UUID PRIMARY KEY,
    college_id UUID NOT NULL REFERENCES colleges(id),
    building_name VARCHAR(150) NOT NULL,
    floor VARCHAR(50),
    room_number VARCHAR(50) NOT NULL,
    display_name VARCHAR(200) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_classroom_college_room UNIQUE (college_id, room_number)
);

CREATE TABLE cameras (
    id UUID PRIMARY KEY,
    classroom_id UUID NOT NULL REFERENCES classrooms(id),
    camera_code VARCHAR(100) NOT NULL UNIQUE,
    vendor_name VARCHAR(100),
    stream_reference VARCHAR(500) NOT NULL,
    status VARCHAR(30) NOT NULL,
    retention_days INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO classrooms (id, college_id, building_name, floor, room_number, display_name, created_at, updated_at)
VALUES (
    'cccccccc-cccc-cccc-cccc-ccccccccccc1',
    '33333333-3333-3333-3333-333333333333',
    'Central Academic Block',
    '2',
    'CSE-201',
    'CSE Block Room 201',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

INSERT INTO cameras (id, classroom_id, camera_code, vendor_name, stream_reference, status, retention_days, created_at, updated_at)
VALUES (
    'dddddddd-dddd-dddd-dddd-ddddddddddd1',
    'cccccccc-cccc-cccc-cccc-ccccccccccc1',
    'CAM-CSE-201-01',
    'SecureVision',
    'rtsp://sample-state-university/gec/cse-201/main',
    'ACTIVE',
    90,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

ALTER TABLE class_schedules
ADD COLUMN classroom_id UUID;

UPDATE class_schedules
SET classroom_id = 'cccccccc-cccc-cccc-cccc-ccccccccccc1'
WHERE id = 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1';

ALTER TABLE class_schedules
ALTER COLUMN classroom_id SET NOT NULL;

ALTER TABLE class_schedules
ADD CONSTRAINT fk_class_schedules_classroom
FOREIGN KEY (classroom_id) REFERENCES classrooms(id);

ALTER TABLE evidence_requests
ADD COLUMN camera_id UUID;

ALTER TABLE evidence_requests
ADD CONSTRAINT fk_evidence_requests_camera
FOREIGN KEY (camera_id) REFERENCES cameras(id);

CREATE INDEX idx_classrooms_college_id ON classrooms(college_id);
CREATE INDEX idx_cameras_classroom_id ON cameras(classroom_id);
CREATE INDEX idx_class_schedules_classroom_id ON class_schedules(classroom_id);
CREATE INDEX idx_evidence_requests_camera_id ON evidence_requests(camera_id);
