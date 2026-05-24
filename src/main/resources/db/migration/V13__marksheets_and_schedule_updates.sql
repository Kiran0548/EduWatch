CREATE TABLE student_marksheets (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL REFERENCES students(id),
    subject_id UUID NOT NULL REFERENCES subjects(id),
    semester INTEGER NOT NULL,
    internal_marks DECIMAL(5,2) NOT NULL DEFAULT 0,
    external_marks DECIMAL(5,2) NOT NULL DEFAULT 0,
    practical_marks DECIMAL(5,2) NOT NULL DEFAULT 0,
    total_marks DECIMAL(6,2) NOT NULL DEFAULT 0,
    grade VARCHAR(20),
    remarks VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_student_marksheets_student_subject UNIQUE (student_id, subject_id)
);

CREATE INDEX idx_student_marksheets_student_id ON student_marksheets(student_id);
CREATE INDEX idx_student_marksheets_subject_id ON student_marksheets(subject_id);
