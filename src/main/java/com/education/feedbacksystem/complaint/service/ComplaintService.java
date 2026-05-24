package com.education.feedbacksystem.complaint.service;

import com.education.feedbacksystem.attendance.dto.AttendanceEligibilityResponse;
import com.education.feedbacksystem.attendance.service.AttendanceService;
import com.education.feedbacksystem.classmanagement.entity.ClassSchedule;
import com.education.feedbacksystem.classmanagement.repository.ClassScheduleRepository;
import com.education.feedbacksystem.common.enums.ComplaintStatus;
import com.education.feedbacksystem.common.exception.BadRequestException;
import com.education.feedbacksystem.common.exception.ResourceNotFoundException;
import com.education.feedbacksystem.complaint.dto.ComplaintAttachmentResponse;
import com.education.feedbacksystem.complaint.dto.ComplaintFilterRequest;
import com.education.feedbacksystem.complaint.dto.ComplaintResponse;
import com.education.feedbacksystem.complaint.dto.ComplaintResponseMapper;
import com.education.feedbacksystem.complaint.dto.CreateComplaintRequest;
import com.education.feedbacksystem.complaint.dto.PublicComplaintResponse;
import com.education.feedbacksystem.complaint.dto.UpdateComplaintStatusRequest;
import com.education.feedbacksystem.complaint.entity.Complaint;
import com.education.feedbacksystem.complaint.entity.ComplaintAttachment;
import com.education.feedbacksystem.complaint.entity.ComplaintStatusHistory;
import com.education.feedbacksystem.complaint.repository.ComplaintAttachmentRepository;
import com.education.feedbacksystem.complaint.repository.ComplaintRepository;
import com.education.feedbacksystem.complaint.repository.ComplaintSpecifications;
import com.education.feedbacksystem.complaint.repository.ComplaintStatusHistoryRepository;
import com.education.feedbacksystem.common.dto.PagedResponse;
import com.education.feedbacksystem.security.CustomUserDetails;
import com.education.feedbacksystem.student.entity.Student;
import com.education.feedbacksystem.student.repository.StudentEnrollmentRepository;
import com.education.feedbacksystem.student.repository.StudentRepository;
import com.education.feedbacksystem.storage.service.FileStorageService;
import com.education.feedbacksystem.subject.entity.Subject;
import com.education.feedbacksystem.subject.repository.SubjectRepository;
import com.education.feedbacksystem.teacher.entity.Teacher;
import com.education.feedbacksystem.teacher.repository.TeacherRepository;
import com.education.feedbacksystem.user.entity.User;
import com.education.feedbacksystem.user.repository.UserRepository;
import java.util.List;
import java.util.UUID;
import java.util.Comparator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Transactional
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final ComplaintAttachmentRepository complaintAttachmentRepository;
    private final ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
    private final StudentRepository studentRepository;
    private final StudentEnrollmentRepository studentEnrollmentRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;
    private final ClassScheduleRepository classScheduleRepository;
    private final UserRepository userRepository;
    private final AttendanceService attendanceService;
    private final FileStorageService fileStorageService;

    public ComplaintResponse submitComplaint(CustomUserDetails currentUser, CreateComplaintRequest request) {
        Student student = studentRepository.findByUserId(currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for current user."));

        if (student.getAppaarId() == null || student.getAppaarId().isBlank()) {
            throw new BadRequestException("Verified student Appaar ID is required before raising a complaint.");
        }

        Teacher teacher = getTeacher(request.getTeacherId());
        Subject subject = getSubject(request.getSubjectId());
        ClassSchedule classSchedule = getOptionalClassSchedule(request.getClassScheduleId());

        validateComplaintMapping(student, teacher, subject, classSchedule);
        validateAttendanceEligibility(student.getId(), teacher.getId(), subject.getId());

        Complaint complaint = new Complaint();
        complaint.setStudent(student);
        complaint.setTeacher(teacher);
        complaint.setSubject(subject);
        complaint.setClassSchedule(classSchedule);
        complaint.setCategory(request.getCategory());
        complaint.setComplaintText(request.getComplaintText().trim());
        complaint.setAnonymousFlag(request.getAnonymousFlag());
        complaint.setIncidentDate(request.getIncidentDate());
        complaint.setIncidentTime(request.getIncidentTime());
        complaint.setStatus(ComplaintStatus.SUBMITTED);

        complaint = complaintRepository.save(complaint);
        createStatusHistory(complaint, ComplaintStatus.SUBMITTED, "Complaint submitted by student.", currentUser.getUserId());

        return getComplaintForStudent(currentUser, complaint.getId());
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> getMyComplaints(CustomUserDetails currentUser) {
        Student student = studentRepository.findByUserId(currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for current user."));

        return complaintRepository.findByStudentIdOrderByCreatedAtDesc(student.getId()).stream()
                .map(ComplaintResponseMapper::toStudentView)
                .toList();
    }

    @Transactional(readOnly = true)
    public ComplaintResponse getComplaintForStudent(CustomUserDetails currentUser, UUID complaintId) {
        Student student = studentRepository.findByUserId(currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for current user."));

        Complaint complaint = complaintRepository.findById(complaintId)
                .filter(existing -> existing.getStudent().getId().equals(student.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found."));

        return ComplaintResponseMapper.toStudentView(complaint);
    }

    @Transactional(readOnly = true)
    public List<PublicComplaintResponse> getPublicComplaints(
            CustomUserDetails currentUser,
            UUID collegeId,
            UUID teacherId,
            int limit
    ) {
        studentRepository.findByUserId(currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for current user."));

        int normalizedLimit = Math.min(Math.max(limit, 1), 50);

        return complaintRepository.findAll().stream()
                .filter(complaint -> collegeId == null
                        || complaint.getTeacher().getCollege().getId().equals(collegeId))
                .filter(complaint -> teacherId == null
                        || complaint.getTeacher().getId().equals(teacherId))
                .sorted(Comparator.comparing(Complaint::getCreatedAt).reversed())
                .limit(normalizedLimit)
                .map(this::toPublicComplaintResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PublicComplaintResponse getPublicComplaint(CustomUserDetails currentUser, UUID complaintId) {
        studentRepository.findByUserId(currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for current user."));

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found."));

        return toPublicComplaintResponse(complaint);
    }

    @Transactional(readOnly = true)
    public PagedResponse<ComplaintResponse> getComplaintQueue(CustomUserDetails currentUser, ComplaintFilterRequest filter) {
        int page = Math.max(filter.getPage(), 0);
        int size = Math.min(Math.max(filter.getSize(), 1), 100);
        User user = getUser(currentUser.getUserId());

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Complaint> complaints = complaintRepository.findAll(
                Specification.allOf(
                        ComplaintSpecifications.withinUserScope(user),
                        ComplaintSpecifications.withFilters(
                                filter.getStatus(),
                                filter.getCategory(),
                                filter.getTeacherId(),
                                filter.getSubjectId(),
                                filter.getCollegeId(),
                                filter.getIncidentDateFrom(),
                                filter.getIncidentDateTo()
                        )
                ),
                pageable
        );

        return PagedResponse.<ComplaintResponse>builder()
                .content(complaints.getContent().stream()
                        .map(ComplaintResponseMapper::toReviewerView)
                        .toList())
                .page(complaints.getNumber())
                .size(complaints.getSize())
                .totalElements(complaints.getTotalElements())
                .totalPages(complaints.getTotalPages())
                .first(complaints.isFirst())
                .last(complaints.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public ComplaintResponse getComplaint(CustomUserDetails currentUser, UUID complaintId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found."));
        ensureComplaintAccess(getUser(currentUser.getUserId()), complaint);
        return ComplaintResponseMapper.toReviewerView(complaint);
    }

    public ComplaintResponse updateComplaintStatus(
            CustomUserDetails currentUser,
            UUID complaintId,
            UpdateComplaintStatusRequest request
    ) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found."));
        ensureComplaintAccess(getUser(currentUser.getUserId()), complaint);
        validateStatusTransition(complaint.getStatus(), request.getStatus());

        complaint.setStatus(request.getStatus());
        complaint = complaintRepository.save(complaint);

        String remarks = request.getRemarks() == null || request.getRemarks().isBlank()
                ? "Complaint status updated to " + request.getStatus().name() + "."
                : request.getRemarks().trim();

        createStatusHistory(complaint, request.getStatus(), remarks, currentUser.getUserId());
        return getComplaint(currentUser, complaintId);
    }

    public ComplaintAttachmentResponse addAttachmentForStudent(
            CustomUserDetails currentUser,
            UUID complaintId,
            MultipartFile file
    ) {
        Student student = studentRepository.findByUserId(currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for current user."));

        Complaint complaint = complaintRepository.findById(complaintId)
                .filter(existing -> existing.getStudent().getId().equals(student.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found."));

        return saveAttachment(complaint, file);
    }

    public ComplaintAttachmentResponse addAttachmentForReviewer(CustomUserDetails currentUser, UUID complaintId, MultipartFile file) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found."));
        ensureComplaintAccess(getUser(currentUser.getUserId()), complaint);

        return saveAttachment(complaint, file);
    }

    @Transactional(readOnly = true)
    public List<ComplaintAttachmentResponse> getMyAttachments(CustomUserDetails currentUser, UUID complaintId) {
        Student student = studentRepository.findByUserId(currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for current user."));

        Complaint complaint = complaintRepository.findById(complaintId)
                .filter(existing -> existing.getStudent().getId().equals(student.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found."));

        return complaintAttachmentRepository.findByComplaintIdOrderByCreatedAtDesc(complaint.getId()).stream()
                .map(ComplaintResponseMapper::toAttachmentResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ComplaintAttachmentResponse> getAttachments(CustomUserDetails currentUser, UUID complaintId) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found."));
        ensureComplaintAccess(getUser(currentUser.getUserId()), complaint);

        return complaintAttachmentRepository.findByComplaintIdOrderByCreatedAtDesc(complaintId).stream()
                .map(ComplaintResponseMapper::toAttachmentResponse)
                .toList();
    }

    private void validateComplaintMapping(Student student, Teacher teacher, Subject subject, ClassSchedule classSchedule) {
        if (!studentEnrollmentRepository.existsByStudentIdAndSubjectId(student.getId(), subject.getId())) {
            throw new BadRequestException("Student is not enrolled in the selected subject.");
        }
        if (!teacher.getCollege().getId().equals(student.getCollege().getId())) {
            throw new BadRequestException("Teacher does not belong to the student's college.");
        }
        if (!subject.getDepartment().getCollege().getId().equals(student.getCollege().getId())) {
            throw new BadRequestException("Subject does not belong to the student's college.");
        }
        if (!classSchedule.getTeacher().getId().equals(teacher.getId())) {
            throw new BadRequestException("Selected class schedule does not belong to the selected teacher.");
        }
        if (!classSchedule.getSubject().getId().equals(subject.getId())) {
            throw new BadRequestException("Selected class schedule does not belong to the selected subject.");
        }
        if (!classSchedule.getSection().equalsIgnoreCase(student.getSection())) {
            throw new BadRequestException("Selected class schedule does not belong to the student's section.");
        }
    }

    private void validateAttendanceEligibility(UUID studentId, UUID teacherId, UUID subjectId) {
        AttendanceEligibilityResponse eligibility = attendanceService.getAttendanceEligibility(studentId, teacherId, subjectId);
        if (!eligibility.isEligible()) {
            throw new BadRequestException("Attendance below 75%. Complaint cannot be submitted.");
        }
    }

    private ComplaintAttachmentResponse saveAttachment(Complaint complaint, MultipartFile file) {
        String storedPath = fileStorageService.storeComplaintAttachment(file, complaint.getId());

        ComplaintAttachment attachment = new ComplaintAttachment();
        attachment.setComplaint(complaint);
        attachment.setFileName(file.getOriginalFilename());
        attachment.setFileUrl(storedPath);

        return ComplaintResponseMapper.toAttachmentResponse(complaintAttachmentRepository.save(attachment));
    }

    private void createStatusHistory(Complaint complaint, ComplaintStatus status, String remarks, UUID updatedByUserId) {
        User updatedBy = getUser(updatedByUserId);

        ComplaintStatusHistory history = new ComplaintStatusHistory();
        history.setComplaint(complaint);
        history.setStatus(status);
        history.setRemarks(remarks);
        history.setUpdatedBy(updatedBy);
        complaintStatusHistoryRepository.save(history);
    }

    private Teacher getTeacher(UUID teacherId) {
        return teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found."));
    }

    private Subject getSubject(UUID subjectId) {
        return subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found."));
    }

    private ClassSchedule getOptionalClassSchedule(UUID classScheduleId) {
        return classScheduleRepository.findById(classScheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Class schedule not found."));
    }

    private PublicComplaintResponse toPublicComplaintResponse(Complaint complaint) {
        return PublicComplaintResponse.builder()
                .id(complaint.getId())
                .teacherId(complaint.getTeacher().getId())
                .teacherName(complaint.getTeacher().getUser().getFullName())
                .subjectId(complaint.getSubject().getId())
                .subjectName(complaint.getSubject().getName())
                .classScheduleId(complaint.getClassSchedule() != null ? complaint.getClassSchedule().getId() : null)
                .collegeId(complaint.getTeacher().getCollege().getId())
                .collegeName(complaint.getTeacher().getCollege().getName())
                .districtId(complaint.getTeacher().getCollege().getDistrict().getId())
                .districtName(complaint.getTeacher().getCollege().getDistrict().getName())
                .departmentId(complaint.getSubject().getDepartment().getId())
                .departmentName(complaint.getSubject().getDepartment().getName())
                .section(complaint.getClassSchedule() != null ? complaint.getClassSchedule().getSection() : null)
                .category(complaint.getCategory())
                .complaintText(complaint.getComplaintText())
                .anonymousFlag(complaint.getAnonymousFlag())
                .incidentDate(complaint.getIncidentDate())
                .incidentTime(complaint.getIncidentTime())
                .status(complaint.getStatus())
                .createdAt(complaint.getCreatedAt())
                .build();
    }

    private User getUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private void validateStatusTransition(ComplaintStatus currentStatus, ComplaintStatus nextStatus) {
        if (!ComplaintWorkflowPolicy.canTransition(currentStatus, nextStatus)) {
            throw new BadRequestException(
                    "Invalid complaint status transition from " + currentStatus.name() + " to " + nextStatus.name() + "."
            );
        }
    }

    private void ensureComplaintAccess(User user, Complaint complaint) {
        switch (user.getRole()) {
            case SUPER_ADMIN -> {
                return;
            }
            case STATE_ADMIN -> {
                if (user.getState() != null
                        && user.getState().getId().equals(complaint.getTeacher().getCollege().getUniversity().getState().getId())) {
                    return;
                }
            }
            case UNIVERSITY_ADMIN -> {
                if (user.getUniversity() != null
                        && user.getUniversity().getId().equals(complaint.getTeacher().getCollege().getUniversity().getId())) {
                    return;
                }
            }
            case STATE_REVIEW_TEAM, REVIEW_SUPERVISOR -> {
                if (user.getState() != null
                        && user.getState().getId().equals(complaint.getTeacher().getCollege().getUniversity().getState().getId())) {
                    return;
                }
            }
            case COLLEGE_ADMIN -> {
                if (user.getCollege() != null
                        && user.getCollege().getId().equals(complaint.getTeacher().getCollege().getId())) {
                    return;
                }
            }
            default -> {
            }
        }

        throw new AccessDeniedException("You are not allowed to access this complaint.");
    }
}
