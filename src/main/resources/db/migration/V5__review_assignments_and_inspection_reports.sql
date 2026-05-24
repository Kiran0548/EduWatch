CREATE TABLE complaint_assignments (
    id UUID PRIMARY KEY,
    complaint_id UUID NOT NULL REFERENCES complaints(id),
    assigned_by_id UUID NOT NULL REFERENCES app_users(id),
    assigned_to_id UUID NOT NULL REFERENCES app_users(id),
    status VARCHAR(30) NOT NULL,
    notes TEXT,
    assigned_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE inspection_reports (
    id UUID PRIMARY KEY,
    complaint_id UUID NOT NULL REFERENCES complaints(id),
    reviewer_id UUID NOT NULL REFERENCES app_users(id),
    decision VARCHAR(30) NOT NULL,
    recommended_action VARCHAR(50),
    finding_summary TEXT NOT NULL,
    internal_notes TEXT,
    submitted_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_complaint_assignments_complaint_id ON complaint_assignments(complaint_id);
CREATE INDEX idx_complaint_assignments_assigned_to_id ON complaint_assignments(assigned_to_id);
CREATE INDEX idx_inspection_reports_complaint_id ON inspection_reports(complaint_id);
