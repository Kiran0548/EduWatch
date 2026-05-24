# Production Backend Roadmap

## Goal

Build a production-grade state education complaint and accountability platform where:

- states contain universities
- universities contain colleges
- colleges contain departments, teachers, students, classrooms, and cameras
- students can submit anonymous complaints against teachers
- complaint eligibility depends on attendance for that teacher and subject
- state-level review teams verify complaints using classroom camera evidence
- actions taken against teachers are recorded and auditable

## Current Status

The current backend already includes:

- institution hierarchy: state, university, college, department
- users, teachers, students
- subjects, enrollments, class schedules
- attendance tracking and 75 percent eligibility checks
- anonymous complaints
- complaint status history
- evidence requests
- camera access logs
- action taken records
- JWT authentication
- role-based authorization

This is a strong MVP foundation, but it is not yet production-ready for the full idea.

## Production Gaps

### 1. Review Team Scope Is Too Narrow

Current behavior:

- `REVIEW_OFFICER` behaves like a college-scoped role in complaint access logic

Production need:

- a state-level investigation team must be able to review complaints across all universities and colleges in its assigned state

Required changes:

- introduce a new role such as `STATE_REVIEW_TEAM`
- scope this role by `state_id`
- update all complaint, evidence, action, and report access rules

### 2. Camera Domain Is Not Modeled Properly

Current behavior:

- evidence requests store a free-text `cameraLocation`
- camera access is logged, but cameras and footage are not modeled

Production need:

- each classroom camera must be a real system entity
- footage access must be traceable and limited

Required new entities:

- `classrooms`
- `cameras`
- `camera_stream_sources`
- `footage_segments` or `evidence_clips`
- optional `camera_health_events`

### 3. Complaint Routing Is Manual

Current behavior:

- complaint ownership is inferred from role scope

Production need:

- each complaint should be assigned explicitly to a review queue and optionally to a reviewer

Required new entities:

- `complaint_assignments`
- `review_queues`
- optional `review_team_members`

### 4. Evidence Governance Is Too Weak

Current behavior:

- reviewer can create evidence request and log access

Production need:

- no unrestricted browsing
- all access must be complaint-bound, time-bound, and auditable

Required workflow rules:

- evidence request must reference a real camera
- request must contain incident time window
- footage review must be approved or self-approved by policy
- access logs must include reason, source IP, actor, and exact clip viewed

### 5. Complaint Lifecycle Needs Harder Business Rules

Current behavior:

- lifecycle exists but is lightweight

Production need:

- enforce transition rules
- prevent invalid jumps
- keep formal case history

Required additions:

- transition policy enforcement
- optional `complaint_decisions`
- optional `inspection_reports`

### 6. Multi-Tenant Data Isolation Needs To Be Broader

Current behavior:

- complaint scope is implemented
- academic read scope was tightened recently

Production need:

- every institution-facing query must be tenant-scoped
- no global list access except `SUPER_ADMIN`

Must be true for:

- teachers
- students
- subjects
- schedules
- classrooms
- cameras
- complaints
- evidence requests
- reports

### 7. Production Security Hardening Is Incomplete

Current behavior:

- JWT and method security exist

Production need:

- secure secret management
- token policy
- auditability
- rate limiting
- abuse prevention

Required additions:

- refresh token or short-lived access strategy
- environment-only secrets
- brute-force login protection
- request rate limiting for auth and complaints
- full audit logs for sensitive actions
- immutable event trail for complaint review and evidence access

### 8. No Production Test Strategy Yet

Current behavior:

- compile succeeds
- there are no automated tests

Production need:

- service, repository, controller, and authorization coverage

Required tests:

- attendance eligibility tests
- complaint anonymity tests
- complaint scope tests by role
- state review team access tests
- evidence request workflow tests
- invalid transition tests
- action recording tests
- integration tests with PostgreSQL and Flyway

## Target Production Architecture

## Core Roles

- `SUPER_ADMIN`
- `STATE_ADMIN`
- `UNIVERSITY_ADMIN`
- `COLLEGE_ADMIN`
- `STATE_REVIEW_TEAM`
- `REVIEW_SUPERVISOR`
- `TEACHER`
- `STUDENT`

Notes:

- `STATE_REVIEW_TEAM` is the operational investigation role
- `REVIEW_SUPERVISOR` can approve escalations, reassignments, and disciplinary closure

## Core Domain Additions

### Classroom And Camera

- `classrooms`
  - `id`
  - `college_id`
  - `building_name`
  - `floor`
  - `room_number`
  - `display_name`
  - `status`

- `cameras`
  - `id`
  - `classroom_id`
  - `camera_code`
  - `vendor_name`
  - `stream_type`
  - `stream_reference`
  - `status`
  - `retention_days`

- `evidence_clips`
  - `id`
  - `evidence_request_id`
  - `camera_id`
  - `clip_start_time`
  - `clip_end_time`
  - `storage_uri`
  - `checksum`
  - `created_by`

### Review Workflow

- `complaint_assignments`
  - `id`
  - `complaint_id`
  - `queue_state_id`
  - `assigned_to_user_id`
  - `assigned_at`
  - `assignment_status`

- `inspection_reports`
  - `id`
  - `complaint_id`
  - `reviewer_id`
  - `finding_summary`
  - `decision`
  - `recommended_action`
  - `submitted_at`

- `disciplinary_actions`
  - can extend current `actions_taken`
  - add policy code, severity, effective period, authority reference

## Recommended Complaint Lifecycle

- `SUBMITTED`
- `ELIGIBILITY_CONFIRMED`
- `ASSIGNED`
- `UNDER_REVIEW`
- `EVIDENCE_REQUESTED`
- `EVIDENCE_AVAILABLE`
- `VERIFIED`
- `REJECTED`
- `ACTION_RECOMMENDED`
- `ACTION_APPROVED`
- `ACTION_TAKEN`
- `CLOSED`
- `ESCALATED`

Rules:

- only valid transitions allowed
- all transitions must create history
- all high-impact transitions should capture actor and remarks

## Recommended Production Flow

### 1. Institution Setup

- create states
- create universities under states
- create colleges under universities
- create departments under colleges
- create classrooms and cameras per college

### 2. Academic Setup

- create teachers and students
- create subjects
- enroll students
- create class schedules
- map schedules to classroom ids

### 3. Attendance

- mark or upload attendance
- compute attendance by student, teacher, subject, and schedule
- block complaint submission if attendance is below threshold

### 4. Complaint Submission

- authenticated student submits complaint
- backend validates:
  - student belongs to subject and class scope
  - teacher teaches that schedule
  - attendance threshold is met
  - incident date aligns with class or acceptable complaint window
- complaint is stored with hidden identity flag
- complaint auto-assigned to state review queue

### 5. Review

- state review team sees complaint queue for its state
- reviewer opens complaint
- reviewer requests evidence for relevant classroom camera and time window
- system creates evidence clip references
- every access is logged

### 6. Decision

- reviewer submits inspection report
- complaint marked `VERIFIED` or `REJECTED`
- if verified, action recommendation is created

### 7. Action

- disciplinary authority approves and records action
- action is linked to complaint
- complaint status becomes `ACTION_TAKEN`
- student sees final outcome summary without internal-only investigation details

## Required Refactors In Current Codebase

### High Priority

1. Replace `REVIEW_OFFICER` scope logic with state-level review scope.
2. Add classroom and camera entities plus migrations.
3. Link `class_schedules` to `classroom_id`.
4. Replace free-text `cameraLocation` with `camera_id`.
5. Add explicit complaint assignment model.
6. Enforce complaint status transition rules in services.

### Medium Priority

1. Add richer reporting for repeated complaints against teachers.
2. Add escalation and SLA tracking.
3. Add reviewer notes versus public resolution notes separation.
4. Add clip or footage reference support for evidence handling.

### Lower Priority

1. Add notifications.
2. Add analytics dashboards.
3. Add abuse scoring and duplicate complaint detection.

## API Roadmap

### New Admin APIs

- `POST /api/v1/classrooms`
- `GET /api/v1/classrooms`
- `POST /api/v1/cameras`
- `GET /api/v1/cameras`
- `PATCH /api/v1/cameras/{id}/status`

### New Review APIs

- `GET /api/v1/review/queue`
- `POST /api/v1/review/assignments`
- `PATCH /api/v1/review/assignments/{id}`
- `POST /api/v1/review/inspection-reports`
- `GET /api/v1/review/inspection-reports/{complaintId}`

### Evidence APIs

- `POST /api/v1/evidence/requests`
- `POST /api/v1/evidence/clips`
- `GET /api/v1/evidence/clips/{id}`
- `POST /api/v1/evidence/access-logs`

### Complaint APIs To Strengthen

- `POST /api/v1/complaints`
- `GET /api/v1/complaints/my`
- `GET /api/v1/complaints`
- `PATCH /api/v1/complaints/{id}/status`

Strengthening needs:

- transition validation
- assignment visibility
- scope filtering
- audit enrichment

## Non-Functional Production Requirements

### Security

- secrets only from environment or vault
- HTTPS only
- JWT key rotation strategy
- strict role checks on every sensitive endpoint
- input validation for all externally supplied IDs and text

### Audit

- audit login
- audit complaint creation
- audit complaint status change
- audit evidence request creation
- audit every camera access
- audit disciplinary action creation

### Privacy

- hide student identity from teachers
- separate internal identity from UI identity
- encrypt especially sensitive fields if required by policy
- define footage retention and deletion rules

### Performance

- paginated complaint queues
- indexed complaint filters
- indexed evidence lookups
- async clip preparation if footage integration is added

### Reliability

- Flyway-only schema changes
- PostgreSQL backups
- structured logs
- health checks
- retry-safe workflow operations

## Testing Strategy

### Unit Tests

- complaint eligibility rules
- complaint scope rules
- evidence request rules
- status transition rules

### Integration Tests

- login flow
- complaint submission flow
- review flow
- evidence flow
- action flow

### Security Tests

- student cannot see reviewer queue
- teacher cannot access complaint identity
- college admin cannot access other college records
- state review team can access all complaints in assigned state only

## Suggested Implementation Order

### Phase 1

- introduce production roles
- refactor authorization and scope rules
- add transition validation
- add automated tests for existing workflow

### Phase 2

- add classrooms, cameras, and schedule-to-classroom mapping
- replace free-text camera location with camera references
- add complaint assignment tables and APIs

### Phase 3

- add inspection reports and formal disciplinary workflow
- strengthen audit logging
- add queue filtering, escalation, and SLA tracking

### Phase 4

- add notification system
- add dashboards and analytics
- prepare infra hardening and deployment checklist

## Immediate Recommendation

Do not jump straight into more endpoints. For a production-level project, the next best move is:

1. finalize role and access model
2. finalize database design for classrooms, cameras, and assignments
3. add tests around complaint anonymity and review scope
4. only then extend the review and evidence APIs

This prevents the project from growing features on top of unstable governance rules.
