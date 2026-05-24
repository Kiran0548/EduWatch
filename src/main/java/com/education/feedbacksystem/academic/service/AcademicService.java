package com.education.feedbacksystem.academic.service;

import com.education.feedbacksystem.classmanagement.dto.ClassScheduleResponse;
import com.education.feedbacksystem.classmanagement.dto.CreateClassScheduleRequest;
import com.education.feedbacksystem.classmanagement.dto.UpdateClassScheduleRequest;
import com.education.feedbacksystem.classmanagement.entity.ClassSchedule;
import com.education.feedbacksystem.classmanagement.repository.ClassScheduleRepository;
import com.education.feedbacksystem.action.repository.ActionTakenRepository;
import com.education.feedbacksystem.attendance.repository.AttendanceRecordRepository;
import com.education.feedbacksystem.common.enums.UserRole;
import com.education.feedbacksystem.common.enums.UserStatus;
import com.education.feedbacksystem.common.exception.BadRequestException;
import com.education.feedbacksystem.common.exception.ResourceNotFoundException;
import com.education.feedbacksystem.complaint.entity.Complaint;
import com.education.feedbacksystem.complaint.repository.ComplaintAttachmentRepository;
import com.education.feedbacksystem.complaint.repository.ComplaintRepository;
import com.education.feedbacksystem.complaint.repository.ComplaintStatusHistoryRepository;
import com.education.feedbacksystem.evidence.entity.EvidenceRequest;
import com.education.feedbacksystem.evidence.repository.CameraAccessLogRepository;
import com.education.feedbacksystem.evidence.repository.EvidenceRequestRepository;
import com.education.feedbacksystem.facility.entity.Classroom;
import com.education.feedbacksystem.facility.service.FacilityService;
import com.education.feedbacksystem.institution.entity.College;
import com.education.feedbacksystem.institution.entity.Department;
import com.education.feedbacksystem.institution.repository.CollegeRepository;
import com.education.feedbacksystem.institution.repository.DepartmentRepository;
import com.education.feedbacksystem.marksheet.dto.StudentMarksheetResponse;
import com.education.feedbacksystem.marksheet.dto.UpsertStudentMarksheetRequest;
import com.education.feedbacksystem.marksheet.entity.StudentMarksheet;
import com.education.feedbacksystem.marksheet.repository.StudentMarksheetRepository;
import com.education.feedbacksystem.review.repository.ComplaintAssignmentRepository;
import com.education.feedbacksystem.review.repository.InspectionReportRepository;
import com.education.feedbacksystem.storage.service.FileStorageService;
import com.education.feedbacksystem.student.dto.BulkCreateStudentsResponse;
import com.education.feedbacksystem.student.dto.BulkCreateStudentsRowResult;
import com.education.feedbacksystem.student.dto.CreateEnrollmentRequest;
import com.education.feedbacksystem.student.dto.CreateStudentRequest;
import com.education.feedbacksystem.student.dto.EnrollmentResponse;
import com.education.feedbacksystem.student.dto.StudentResponse;
import com.education.feedbacksystem.student.entity.Student;
import com.education.feedbacksystem.student.entity.StudentEnrollment;
import com.education.feedbacksystem.student.repository.StudentEnrollmentRepository;
import com.education.feedbacksystem.student.repository.StudentRepository;
import com.education.feedbacksystem.subject.dto.CreateSubjectRequest;
import com.education.feedbacksystem.subject.dto.SubjectResponse;
import com.education.feedbacksystem.subject.entity.Subject;
import com.education.feedbacksystem.subject.repository.SubjectRepository;
import com.education.feedbacksystem.security.CustomUserDetails;
import com.education.feedbacksystem.teacher.dto.CreateTeacherRequest;
import com.education.feedbacksystem.teacher.dto.TeacherResponse;
import com.education.feedbacksystem.teacher.entity.Teacher;
import com.education.feedbacksystem.teacher.repository.TeacherRepository;
import com.education.feedbacksystem.user.entity.User;
import com.education.feedbacksystem.user.repository.UserRepository;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional
public class AcademicService {

    private final UserRepository userRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final StudentEnrollmentRepository studentEnrollmentRepository;
    private final StudentMarksheetRepository studentMarksheetRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final ComplaintRepository complaintRepository;
    private final ComplaintAttachmentRepository complaintAttachmentRepository;
    private final ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
    private final ComplaintAssignmentRepository complaintAssignmentRepository;
    private final InspectionReportRepository inspectionReportRepository;
    private final EvidenceRequestRepository evidenceRequestRepository;
    private final CameraAccessLogRepository cameraAccessLogRepository;
    private final ActionTakenRepository actionTakenRepository;
    private final ClassScheduleRepository classScheduleRepository;
    private final CollegeRepository collegeRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final FacilityService facilityService;
    private final FileStorageService fileStorageService;

    public TeacherResponse createTeacher(CreateTeacherRequest request) {
        ensureEmailAvailable(request.getEmail());
        teacherRepository.findByEmployeeCode(request.getEmployeeCode().trim())
                .ifPresent(existing -> {
                    throw new BadRequestException("Teacher with this employee code already exists.");
                });

        College college = getCollege(request.getCollegeId());
        Department department = getDepartment(request.getDepartmentId());
        validateDepartmentBelongsToCollege(department, college);

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.TEACHER);
        user.setStatus(UserStatus.ACTIVE);
        user.setCollege(college);
        user.setUniversity(college.getUniversity());
        user.setState(college.getUniversity().getState());
        user = userRepository.save(user);

        Teacher teacher = new Teacher();
        teacher.setUser(user);
        teacher.setCollege(college);
        teacher.setDepartment(department);
        teacher.setEmployeeCode(request.getEmployeeCode().trim());
        teacher.setDesignation(normalize(request.getDesignation()));

        return toTeacherResponse(teacherRepository.save(teacher));
    }

    @Transactional(readOnly = true)
    public List<TeacherResponse> getTeachers(CustomUserDetails currentUser) {
        User user = getUser(currentUser.getUserId());
        return teacherRepository.findAll().stream()
                .filter(teacher -> canAccessCollege(user, teacher.getCollege()))
                .map(this::toTeacherResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TeacherResponse getTeacher(CustomUserDetails currentUser, UUID teacherId) {
        User user = getUser(currentUser.getUserId());
        Teacher teacher = getTeacherEntity(teacherId);
        ensureAccess(canAccessCollege(user, teacher.getCollege()));
        return toTeacherResponse(teacher);
    }

    @Transactional(readOnly = true)
    public TeacherResponse getTeacherByUserId(CustomUserDetails currentUser) {
        Teacher teacher = teacherRepository.findByUserId(currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Teacher profile not found for current user."));
        return toTeacherResponse(teacher);
    }

    public StudentResponse createStudent(CustomUserDetails currentUser, CreateStudentRequest request) {
        User creator = getUser(currentUser.getUserId());
        return createStudentInternal(creator, request);
    }

    public BulkCreateStudentsResponse bulkCreateStudents(CustomUserDetails currentUser, MultipartFile file, UUID collegeId) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("CSV file is required.");
        }

        User creator = getUser(currentUser.getUserId());
        College college = resolveCollegeForStudentCreation(creator, collegeId);
        List<BulkCreateStudentsRowResult> results = new ArrayList<>();
        int totalRows = 0;
        int successfulRows = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null || header.isBlank()) {
                throw new BadRequestException("CSV file is empty.");
            }

            validateStudentBulkHeader(header);

            String line;
            int rowNumber = 1;
            while ((line = reader.readLine()) != null) {
                rowNumber++;
                if (line.isBlank()) {
                    continue;
                }

                totalRows++;
                try {
                    CreateStudentRequest request = parseStudentBulkRow(line, college);
                    StudentResponse student = createStudentInternal(creator, request);
                    successfulRows++;
                    results.add(BulkCreateStudentsRowResult.builder()
                            .rowNumber(rowNumber)
                            .success(true)
                            .message("Student account created. First login will force a password change.")
                            .email(student.getEmail())
                            .rollNumber(student.getRollNumber())
                            .build());
                } catch (Exception ex) {
                    results.add(BulkCreateStudentsRowResult.builder()
                            .rowNumber(rowNumber)
                            .success(false)
                            .message(ex.getMessage())
                            .build());
                }
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read student CSV file.", ex);
        }

        return BulkCreateStudentsResponse.builder()
                .totalRows(totalRows)
                .successfulRows(successfulRows)
                .failedRows(totalRows - successfulRows)
                .results(results)
                .build();
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentByUserId(CustomUserDetails currentUser) {
        Student student = studentRepository.findByUserId(currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for current user."));
        return toStudentResponse(student);
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getStudents(CustomUserDetails currentUser) {
        User user = getUser(currentUser.getUserId());
        return studentRepository.findAll().stream()
                .filter(student -> canAccessCollege(user, student.getCollege()))
                .map(this::toStudentResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudent(CustomUserDetails currentUser, UUID studentId) {
        User user = getUser(currentUser.getUserId());
        Student student = getStudentEntity(studentId);
        ensureAccess(canAccessCollege(user, student.getCollege()));
        return toStudentResponse(student);
    }

    public void deleteStudent(CustomUserDetails currentUser, UUID studentId) {
        User user = getUser(currentUser.getUserId());
        if (user.getRole() != UserRole.SUPER_ADMIN) {
            throw new AccessDeniedException("Only the super admin can delete student accounts.");
        }

        Student student = getStudentEntity(studentId);
        UUID userId = student.getUser().getId();

        for (Complaint complaint : complaintRepository.findByStudentId(studentId)) {
            for (var attachment : complaintAttachmentRepository.findByComplaintId(complaint.getId())) {
                fileStorageService.deleteIfExists(attachment.getFileUrl());
            }
            complaintAttachmentRepository.deleteAll(complaintAttachmentRepository.findByComplaintId(complaint.getId()));
            complaintStatusHistoryRepository.deleteAll(complaintStatusHistoryRepository.findByComplaintId(complaint.getId()));
            complaintAssignmentRepository.deleteAll(complaintAssignmentRepository.findByComplaintIdOrderByAssignedAtDesc(complaint.getId()));
            inspectionReportRepository.deleteAll(inspectionReportRepository.findByComplaintIdOrderBySubmittedAtDesc(complaint.getId()));

            for (EvidenceRequest evidenceRequest : evidenceRequestRepository.findByComplaintId(complaint.getId())) {
                cameraAccessLogRepository.deleteAll(cameraAccessLogRepository.findByEvidenceRequestIdOrderByCreatedAtDesc(evidenceRequest.getId()));
            }
            evidenceRequestRepository.deleteAll(evidenceRequestRepository.findByComplaintId(complaint.getId()));
            actionTakenRepository.deleteAll(actionTakenRepository.findByComplaintIdOrderByActionDateDesc(complaint.getId()));
        }

        complaintRepository.deleteAll(complaintRepository.findByStudentId(studentId));
        attendanceRecordRepository.deleteAll(attendanceRecordRepository.findByStudentId(studentId));
        studentMarksheetRepository.deleteAll(studentMarksheetRepository.findByStudentId(studentId));
        studentEnrollmentRepository.deleteAll(studentEnrollmentRepository.findByStudentId(studentId));
        studentRepository.delete(student);
        userRepository.deleteById(userId);
    }

    public SubjectResponse createSubject(CreateSubjectRequest request) {
        subjectRepository.findByCode(request.getCode().trim())
                .ifPresent(existing -> {
                    throw new BadRequestException("Subject with this code already exists.");
                });

        Department department = getDepartment(request.getDepartmentId());

        Subject subject = new Subject();
        subject.setDepartment(department);
        subject.setName(request.getName().trim());
        subject.setCode(request.getCode().trim());
        subject.setSemester(request.getSemester());

        return toSubjectResponse(subjectRepository.save(subject));
    }

    @Transactional(readOnly = true)
    public List<SubjectResponse> getSubjects(CustomUserDetails currentUser) {
        User user = getUser(currentUser.getUserId());
        return subjectRepository.findAll().stream()
                .filter(subject -> canAccessCollege(user, subject.getDepartment().getCollege()))
                .map(this::toSubjectResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SubjectResponse getSubject(CustomUserDetails currentUser, UUID subjectId) {
        User user = getUser(currentUser.getUserId());
        Subject subject = getSubjectEntity(subjectId);
        ensureAccess(canAccessCollege(user, subject.getDepartment().getCollege()));
        return toSubjectResponse(subject);
    }

    public EnrollmentResponse createEnrollment(CreateEnrollmentRequest request) {
        Student student = getStudentEntity(request.getStudentId());
        Subject subject = getSubjectEntity(request.getSubjectId());

        if (studentEnrollmentRepository.existsByStudentIdAndSubjectId(student.getId(), subject.getId())) {
            throw new BadRequestException("This student is already enrolled in the selected subject.");
        }

        StudentEnrollment enrollment = new StudentEnrollment();
        enrollment.setStudent(student);
        enrollment.setSubject(subject);

        return toEnrollmentResponse(studentEnrollmentRepository.save(enrollment));
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getEnrollments(CustomUserDetails currentUser) {
        User user = getUser(currentUser.getUserId());
        Stream<StudentEnrollment> stream = studentEnrollmentRepository.findAll().stream();

        if (user.getRole() == UserRole.STUDENT) {
            Student student = studentRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for current user."));
            stream = stream.filter(enrollment -> enrollment.getStudent().getId().equals(student.getId()));
        } else {
            stream = stream.filter(enrollment -> canAccessCollege(user, enrollment.getStudent().getCollege()));
        }

        return stream.map(this::toEnrollmentResponse).toList();
    }

    public ClassScheduleResponse createClassSchedule(CreateClassScheduleRequest request) {
        ClassSchedule classSchedule = new ClassSchedule();
        applyClassSchedule(classSchedule, request.getSubjectId(), request.getTeacherId(), request.getCollegeId(),
                request.getClassroomId(), request.getSection(), request.getRoomNumber(), request.getScheduledDay(),
                request.getStartTime(), request.getEndTime());
        return toClassScheduleResponse(classScheduleRepository.save(classSchedule));
    }

    public ClassScheduleResponse updateClassSchedule(UUID classScheduleId, UpdateClassScheduleRequest request) {
        ClassSchedule classSchedule = getClassScheduleEntity(classScheduleId);
        applyClassSchedule(classSchedule, request.getSubjectId(), request.getTeacherId(), request.getCollegeId(),
                request.getClassroomId(), request.getSection(), request.getRoomNumber(), request.getScheduledDay(),
                request.getStartTime(), request.getEndTime());
        return toClassScheduleResponse(classScheduleRepository.save(classSchedule));
    }

    public StudentMarksheetResponse upsertStudentMarksheet(CustomUserDetails currentUser, UpsertStudentMarksheetRequest request) {
        User user = getUser(currentUser.getUserId());
        Student student = getStudentEntity(request.getStudentId());
        Subject subject = getSubjectEntity(request.getSubjectId());

        ensureAccess(canAccessCollege(user, student.getCollege()));
        validateDepartmentBelongsToCollege(subject.getDepartment(), student.getCollege());

        if (!student.getDepartment().getId().equals(subject.getDepartment().getId())) {
            throw new BadRequestException("Student and subject must belong to the same department.");
        }
        if (!student.getSemester().equals(request.getSemester())) {
            throw new BadRequestException("Marksheet semester must match the student's current semester.");
        }
        if (!subject.getSemester().equals(request.getSemester())) {
            throw new BadRequestException("Marksheet semester must match the subject semester.");
        }

        StudentMarksheet marksheet = studentMarksheetRepository
                .findByStudentIdAndSubjectId(student.getId(), subject.getId())
                .orElseGet(StudentMarksheet::new);

        marksheet.setStudent(student);
        marksheet.setSubject(subject);
        marksheet.setSemester(request.getSemester());
        marksheet.setInternalMarks(scaleMarks(request.getInternalMarks()));
        marksheet.setExternalMarks(scaleMarks(request.getExternalMarks()));
        marksheet.setPracticalMarks(scaleMarks(request.getPracticalMarks()));
        marksheet.setTotalMarks(scaleMarks(
                request.getInternalMarks().add(request.getExternalMarks()).add(request.getPracticalMarks())
        ));
        marksheet.setGrade(normalize(request.getGrade()));
        marksheet.setRemarks(normalize(request.getRemarks()));

        return toStudentMarksheetResponse(studentMarksheetRepository.save(marksheet));
    }

    @Transactional(readOnly = true)
    public List<StudentMarksheetResponse> getStudentMarksheets(CustomUserDetails currentUser, UUID studentId) {
        User user = getUser(currentUser.getUserId());

        Stream<StudentMarksheet> stream = studentMarksheetRepository.findAll().stream();
        if (user.getRole() == UserRole.STUDENT) {
            Student student = studentRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for current user."));
            stream = stream.filter(marksheet -> marksheet.getStudent().getId().equals(student.getId()));
        } else {
            stream = stream.filter(marksheet -> canAccessCollege(user, marksheet.getStudent().getCollege()));
            if (studentId != null) {
                stream = stream.filter(marksheet -> marksheet.getStudent().getId().equals(studentId));
            }
        }

        return stream.map(this::toStudentMarksheetResponse).toList();
    }

    @Transactional(readOnly = true)
    public StudentMarksheetResponse getStudentMarksheet(CustomUserDetails currentUser, UUID marksheetId) {
        User user = getUser(currentUser.getUserId());
        StudentMarksheet marksheet = getStudentMarksheetEntity(marksheetId);
        ensureAccess(canAccessStudentMarksheet(user, marksheet));
        return toStudentMarksheetResponse(marksheet);
    }

    @Transactional(readOnly = true)
    public List<ClassScheduleResponse> getClassSchedules(CustomUserDetails currentUser) {
        User user = getUser(currentUser.getUserId());
        Predicate<ClassSchedule> scope = classSchedule -> canAccessCollege(user, classSchedule.getCollege());

        if (user.getRole() == UserRole.TEACHER) {
            Teacher teacher = teacherRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher profile not found for current user."));
            scope = scope.and(classSchedule -> classSchedule.getTeacher().getId().equals(teacher.getId()));
        }

        if (user.getRole() == UserRole.STUDENT) {
            Student student = studentRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for current user."));
            scope = scope.and(classSchedule -> classSchedule.getSection().equalsIgnoreCase(student.getSection()));
        }

        return classScheduleRepository.findAll().stream()
                .filter(scope)
                .map(this::toClassScheduleResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClassScheduleResponse getClassSchedule(CustomUserDetails currentUser, UUID classScheduleId) {
        User user = getUser(currentUser.getUserId());
        ClassSchedule classSchedule = getClassScheduleEntity(classScheduleId);
        ensureAccess(canAccessClassSchedule(user, classSchedule));
        return toClassScheduleResponse(classSchedule);
    }

    private void ensureEmailAvailable(String email) {
        userRepository.findByEmailIgnoreCase(email.trim())
                .ifPresent(existing -> {
                    throw new BadRequestException("User with this email already exists.");
                });
    }

    private void validateDepartmentBelongsToCollege(Department department, College college) {
        if (!department.getCollege().getId().equals(college.getId())) {
            throw new BadRequestException("Department does not belong to the selected college.");
        }
    }

    private StudentResponse createStudentInternal(User creator, CreateStudentRequest request) {
        ensureEmailAvailable(request.getEmail());
        studentRepository.findByRollNumber(request.getRollNumber().trim())
                .ifPresent(existing -> {
                    throw new BadRequestException("Student with this roll number already exists.");
                });
        studentRepository.findByAppaarId(request.getAppaarId().trim())
                .ifPresent(existing -> {
                    throw new BadRequestException("Student with this Appaar ID already exists.");
                });

        College college = resolveCollegeForStudentCreation(creator, request.getCollegeId());
        Department department = getDepartment(request.getDepartmentId());
        validateDepartmentBelongsToCollege(department, college);

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(request.getEmail().trim().toLowerCase(Locale.ROOT));
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.STUDENT);
        user.setStatus(UserStatus.ACTIVE);
        user.setMustChangePassword(true);
        user.setCollege(college);
        user.setUniversity(college.getUniversity());
        user.setState(college.getUniversity().getState());
        user = userRepository.save(user);

        Student student = new Student();
        student.setUser(user);
        student.setCollege(college);
        student.setDepartment(department);
        student.setRollNumber(request.getRollNumber().trim());
        student.setAppaarId(request.getAppaarId().trim());
        student.setSemester(request.getSemester());
        student.setSection(request.getSection().trim());

        return toStudentResponse(studentRepository.save(student));
    }

    private College resolveCollegeForStudentCreation(User creator, UUID requestedCollegeId) {
        if (creator.getRole() == UserRole.COLLEGE_ADMIN || creator.getRole() == UserRole.TEACHER) {
            if (creator.getCollege() == null) {
                throw new AccessDeniedException("No college is linked to the current user.");
            }
            if (requestedCollegeId != null && !creator.getCollege().getId().equals(requestedCollegeId)) {
                throw new AccessDeniedException("You are not allowed to create students for another college.");
            }
            return creator.getCollege();
        }

        if (requestedCollegeId == null) {
            throw new BadRequestException("College id is required.");
        }

        College college = getCollege(requestedCollegeId);
        ensureAccess(canAccessCollege(creator, college));
        return college;
    }

    private void validateStudentBulkHeader(String header) {
        String normalized = header.trim().toLowerCase(Locale.ROOT).replace(" ", "");
        String expected = "fullname,email,rollnumber,appaarid,semester,section,departmentname,password";
        if (!normalized.equals(expected)) {
            throw new BadRequestException(
                    "Invalid CSV header. Expected: fullName,email,rollNumber,appaarId,semester,section,departmentName,password"
            );
        }
    }

    private CreateStudentRequest parseStudentBulkRow(String line, College college) {
        String[] parts = line.split(",", -1);
        if (parts.length != 8) {
            throw new BadRequestException("Each student CSV row must contain 8 columns.");
        }

        String departmentName = parts[6].trim();
        Department department = departmentRepository.findByCollegeIdAndNameIgnoreCase(college.getId(), departmentName)
                .orElseThrow(() -> new BadRequestException("Department not found for this college: " + departmentName));

        CreateStudentRequest request = new CreateStudentRequest();
        request.setFullName(parts[0].trim());
        request.setEmail(parts[1].trim().toLowerCase(Locale.ROOT));
        request.setRollNumber(parts[2].trim());
        request.setAppaarId(parts[3].trim());
        request.setSemester(Integer.parseInt(parts[4].trim()));
        request.setSection(parts[5].trim());
        request.setDepartmentId(department.getId());
        request.setCollegeId(college.getId());
        request.setPassword(parts[7].trim());
        return request;
    }

    private User getUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private College getCollege(UUID collegeId) {
        return collegeRepository.findById(collegeId)
                .orElseThrow(() -> new ResourceNotFoundException("College not found."));
    }

    private Department getDepartment(UUID departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found."));
    }

    private Teacher getTeacherEntity(UUID teacherId) {
        return teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found."));
    }

    private Student getStudentEntity(UUID studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found."));
    }

    private Subject getSubjectEntity(UUID subjectId) {
        return subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found."));
    }

    private ClassSchedule getClassScheduleEntity(UUID classScheduleId) {
        return classScheduleRepository.findById(classScheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Class schedule not found."));
    }

    private StudentMarksheet getStudentMarksheetEntity(UUID marksheetId) {
        return studentMarksheetRepository.findById(marksheetId)
                .orElseThrow(() -> new ResourceNotFoundException("Student marksheet not found."));
    }

    private TeacherResponse toTeacherResponse(Teacher teacher) {
        return TeacherResponse.builder()
                .id(teacher.getId())
                .userId(teacher.getUser().getId())
                .fullName(teacher.getUser().getFullName())
                .email(teacher.getUser().getEmail())
                .employeeCode(teacher.getEmployeeCode())
                .designation(teacher.getDesignation())
                .collegeId(teacher.getCollege().getId())
                .collegeName(teacher.getCollege().getName())
                .departmentId(teacher.getDepartment().getId())
                .departmentName(teacher.getDepartment().getName())
                .createdAt(teacher.getCreatedAt())
                .updatedAt(teacher.getUpdatedAt())
                .build();
    }

    private StudentResponse toStudentResponse(Student student) {
        return StudentResponse.builder()
                .id(student.getId())
                .userId(student.getUser().getId())
                .fullName(student.getUser().getFullName())
                .email(student.getUser().getEmail())
                .rollNumber(student.getRollNumber())
                .appaarId(student.getAppaarId())
                .semester(student.getSemester())
                .section(student.getSection())
                .collegeId(student.getCollege().getId())
                .collegeName(student.getCollege().getName())
                .departmentId(student.getDepartment().getId())
                .departmentName(student.getDepartment().getName())
                .createdAt(student.getCreatedAt())
                .updatedAt(student.getUpdatedAt())
                .build();
    }

    private SubjectResponse toSubjectResponse(Subject subject) {
        return SubjectResponse.builder()
                .id(subject.getId())
                .name(subject.getName())
                .code(subject.getCode())
                .semester(subject.getSemester())
                .departmentId(subject.getDepartment().getId())
                .departmentName(subject.getDepartment().getName())
                .createdAt(subject.getCreatedAt())
                .updatedAt(subject.getUpdatedAt())
                .build();
    }

    private EnrollmentResponse toEnrollmentResponse(StudentEnrollment enrollment) {
        return EnrollmentResponse.builder()
                .id(enrollment.getId())
                .studentId(enrollment.getStudent().getId())
                .studentName(enrollment.getStudent().getUser().getFullName())
                .subjectId(enrollment.getSubject().getId())
                .subjectName(enrollment.getSubject().getName())
                .subjectCode(enrollment.getSubject().getCode())
                .createdAt(enrollment.getCreatedAt())
                .build();
    }

    private ClassScheduleResponse toClassScheduleResponse(ClassSchedule classSchedule) {
        return ClassScheduleResponse.builder()
                .id(classSchedule.getId())
                .subjectId(classSchedule.getSubject().getId())
                .subjectName(classSchedule.getSubject().getName())
                .subjectCode(classSchedule.getSubject().getCode())
                .teacherId(classSchedule.getTeacher().getId())
                .teacherName(classSchedule.getTeacher().getUser().getFullName())
                .collegeId(classSchedule.getCollege().getId())
                .collegeName(classSchedule.getCollege().getName())
                .departmentId(classSchedule.getSubject().getDepartment().getId())
                .departmentName(classSchedule.getSubject().getDepartment().getName())
                .classroomId(classSchedule.getClassroom().getId())
                .classroomDisplayName(classSchedule.getClassroom().getDisplayName())
                .section(classSchedule.getSection())
                .roomNumber(classSchedule.getRoomNumber())
                .scheduledDay(classSchedule.getScheduledDay())
                .startTime(classSchedule.getStartTime())
                .endTime(classSchedule.getEndTime())
                .createdAt(classSchedule.getCreatedAt())
                .updatedAt(classSchedule.getUpdatedAt())
                .build();
    }

    private StudentMarksheetResponse toStudentMarksheetResponse(StudentMarksheet marksheet) {
        return StudentMarksheetResponse.builder()
                .id(marksheet.getId())
                .studentId(marksheet.getStudent().getId())
                .studentName(marksheet.getStudent().getUser().getFullName())
                .rollNumber(marksheet.getStudent().getRollNumber())
                .subjectId(marksheet.getSubject().getId())
                .subjectName(marksheet.getSubject().getName())
                .subjectCode(marksheet.getSubject().getCode())
                .semester(marksheet.getSemester())
                .internalMarks(marksheet.getInternalMarks())
                .externalMarks(marksheet.getExternalMarks())
                .practicalMarks(marksheet.getPracticalMarks())
                .totalMarks(marksheet.getTotalMarks())
                .grade(marksheet.getGrade())
                .remarks(marksheet.getRemarks())
                .createdAt(marksheet.getCreatedAt())
                .updatedAt(marksheet.getUpdatedAt())
                .build();
    }

    private void applyClassSchedule(
            ClassSchedule classSchedule,
            UUID subjectId,
            UUID teacherId,
            UUID collegeId,
            UUID classroomId,
            String section,
            String roomNumber,
            Integer scheduledDay,
            java.time.LocalTime startTime,
            java.time.LocalTime endTime
    ) {
        if (!endTime.isAfter(startTime)) {
            throw new BadRequestException("End time must be after start time.");
        }

        Subject subject = getSubjectEntity(subjectId);
        Teacher teacher = getTeacherEntity(teacherId);
        College college = getCollege(collegeId);
        Classroom classroom = facilityService.getClassroomEntity(classroomId);

        if (!teacher.getCollege().getId().equals(college.getId())) {
            throw new BadRequestException("Teacher does not belong to the selected college.");
        }
        if (!subject.getDepartment().getCollege().getId().equals(college.getId())) {
            throw new BadRequestException("Subject does not belong to the selected college.");
        }
        if (!classroom.getCollege().getId().equals(college.getId())) {
            throw new BadRequestException("Classroom does not belong to the selected college.");
        }

        classSchedule.setSubject(subject);
        classSchedule.setTeacher(teacher);
        classSchedule.setCollege(college);
        classSchedule.setClassroom(classroom);
        classSchedule.setSection(section.trim());
        classSchedule.setRoomNumber(normalize(roomNumber));
        classSchedule.setScheduledDay(scheduledDay);
        classSchedule.setStartTime(startTime);
        classSchedule.setEndTime(endTime);
    }

    private BigDecimal scaleMarks(BigDecimal value) {
        return value.setScale(2, java.math.RoundingMode.HALF_UP);
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private void ensureAccess(boolean allowed) {
        if (!allowed) {
            throw new AccessDeniedException("You are not allowed to access this resource.");
        }
    }

    private boolean canAccessClassSchedule(User user, ClassSchedule classSchedule) {
        if (!canAccessCollege(user, classSchedule.getCollege())) {
            return false;
        }

        return switch (user.getRole()) {
            case TEACHER -> {
                Teacher teacher = teacherRepository.findByUserId(user.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Teacher profile not found for current user."));
                yield classSchedule.getTeacher().getId().equals(teacher.getId());
            }
            case STUDENT -> {
                Student student = studentRepository.findByUserId(user.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for current user."));
                yield classSchedule.getSection().equalsIgnoreCase(student.getSection());
            }
            default -> true;
        };
    }

    private boolean canAccessStudentMarksheet(User user, StudentMarksheet marksheet) {
        if (!canAccessCollege(user, marksheet.getStudent().getCollege())) {
            return false;
        }

        if (user.getRole() == UserRole.STUDENT) {
            Student student = studentRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for current user."));
            return marksheet.getStudent().getId().equals(student.getId());
        }

        return true;
    }

    private boolean canAccessCollege(User user, College college) {
        return switch (user.getRole()) {
            case SUPER_ADMIN -> true;
            case STATE_ADMIN -> user.getState() != null
                    && user.getState().getId().equals(college.getUniversity().getState().getId());
            case STATE_REVIEW_TEAM, REVIEW_SUPERVISOR -> user.getState() != null
                    && user.getState().getId().equals(college.getUniversity().getState().getId());
            case UNIVERSITY_ADMIN -> user.getUniversity() != null
                    && user.getUniversity().getId().equals(college.getUniversity().getId());
            case COLLEGE_ADMIN, TEACHER, STUDENT -> user.getCollege() != null
                    && user.getCollege().getId().equals(college.getId());
        };
    }
}
