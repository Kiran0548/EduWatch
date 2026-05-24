# Education Feedback System Backend

Spring Boot backend for an anonymous student complaint and academic accountability platform.

## Stack

- Java 21
- Spring Boot 3
- Spring Security with JWT
- Spring Data JPA
- PostgreSQL
- H2 for local development
- Flyway
- Swagger / OpenAPI

## What is implemented

- JWT authentication
- Institution management
- Academic setup
- Attendance tracking
- Complaint submission with 75% attendance enforcement
- Complaint review and status tracking
- Evidence request workflow
- Camera access audit logs
- Action / punishment recording
- Seed data for local testing

## Profiles

- `prod` is the default profile and uses PostgreSQL.
- `dev` uses in-memory `h2` and enables the H2 console.

## Run locally with Docker

### 1. Start PostgreSQL and the app

```bash
docker compose up --build
```

App URLs:

- API base: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- Health: `http://localhost:8080/actuator/health`

## Run locally without Docker

### Option A: Production-like local run with PostgreSQL

Start PostgreSQL and keep the default `prod` profile:

```bash
mvn spring-boot:run
```

Defaults expected by the app:

```bash
DB_URL=jdbc:postgresql://localhost:5432/education_feedback_db
DB_USERNAME=postgres
DB_PASSWORD=postgres
JWT_SECRET=replace-this-with-a-long-random-secret-for-production-1234567890
JWT_ACCESS_TOKEN_EXPIRATION=86400000
```

### Option B: Quick local run with H2

Use the `dev` profile when you want an in-memory database:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Extra dev-only URL:

- H2 console: `http://localhost:8080/h2-console`

### PostgreSQL database name

Create a database named:

`education_feedback_db`

## Seeded test users

Password for all seeded users:

`Admin@123`

Users:

- `admin@efs.local` - `SUPER_ADMIN`
- `reviewer@efs.local` - `STATE_REVIEW_TEAM`
- `teacher@efs.local` - `TEACHER`
- `student@efs.local` - `STUDENT`

## First test flow

### 1. Login

`POST /api/v1/auth/login`

```json
{
  "email": "student@efs.local",
  "password": "Admin@123"
}
```

Copy the returned bearer token.

### 2. Open Swagger and authorize

Use the `Authorize` button and paste:

`Bearer <your-token>`

### 3. Check attendance eligibility

`GET /api/v1/attendance/eligibility?studentId=77777777-7777-7777-7777-777777777771&teacherId=66666666-6666-6666-6666-666666666661&subjectId=88888888-8888-8888-8888-888888888881`

This seeded student should be eligible because attendance is 75%.

### 4. Submit a complaint

`POST /api/v1/complaints`

```json
{
  "teacherId": "66666666-6666-6666-6666-666666666661",
  "subjectId": "88888888-8888-8888-8888-888888888881",
  "classScheduleId": "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1",
  "category": "CLASS_NOT_CONDUCTED",
  "complaintText": "The scheduled class was not conducted.",
  "incidentDate": "2026-05-07",
  "incidentTime": "10:00:00",
  "anonymousFlag": true
}
```

### 5. Review the complaint

Login as:

`reviewer@efs.local`

This seeded reviewer is promoted to `STATE_REVIEW_TEAM` by Flyway migration `V3__promote_review_roles.sql`.

Then use:

- `GET /api/v1/complaints`
- `PATCH /api/v1/complaints/{complaintId}/status`
- `POST /api/v1/evidence/requests`
- `POST /api/v1/actions`

## Important notes

- Flyway runs automatically on startup.
- Seed data is inserted by migration `V2__seed_default_data.sql`.
- The current seeded JWT secret is for local development only.
- For production, replace DB credentials, JWT secret, and seeded users.
- Maven is configured to use a workspace-local repository under `.m2/repository` so builds do not depend on your global Maven cache permissions.

## Suggested next improvements

- bulk attendance upload via CSV
- attachment upload for complaints
- filtering and pagination
- report dashboards
- integration tests
- role-specific authorization hardening for ownership checks

## Attendance CSV upload

Endpoint:

`POST /api/v1/attendance/upload`

Form field:

`file`

CSV header format:

```csv
classScheduleId,studentId,classDate,status
aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1,77777777-7777-7777-7777-777777777771,2026-05-09,PRESENT
aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1,77777777-7777-7777-7777-777777777771,2026-05-10,ABSENT
```

Allowed status values:

- `PRESENT`
- `ABSENT`
- `LEAVE`
