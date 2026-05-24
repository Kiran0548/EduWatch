package com.education.feedbacksystem.review.service;

import com.education.feedbacksystem.common.dto.PagedResponse;
import com.education.feedbacksystem.common.enums.ComplaintAssignmentStatus;
import com.education.feedbacksystem.common.enums.ComplaintStatus;
import com.education.feedbacksystem.common.enums.InspectionDecision;
import com.education.feedbacksystem.common.enums.UserRole;
import com.education.feedbacksystem.common.exception.BadRequestException;
import com.education.feedbacksystem.common.exception.ResourceNotFoundException;
import com.education.feedbacksystem.complaint.entity.Complaint;
import com.education.feedbacksystem.complaint.repository.ComplaintRepository;
import com.education.feedbacksystem.complaint.service.ComplaintWorkflowPolicy;
import com.education.feedbacksystem.review.dto.ComplaintAssignmentResponse;
import com.education.feedbacksystem.review.dto.CreateComplaintAssignmentRequest;
import com.education.feedbacksystem.review.dto.CreateInspectionReportRequest;
import com.education.feedbacksystem.review.dto.InspectionReportResponse;
import com.education.feedbacksystem.review.entity.ComplaintAssignment;
import com.education.feedbacksystem.review.entity.InspectionReport;
import com.education.feedbacksystem.review.repository.ComplaintAssignmentRepository;
import com.education.feedbacksystem.review.repository.InspectionReportRepository;
import com.education.feedbacksystem.security.CustomUserDetails;
import com.education.feedbacksystem.user.entity.User;
import com.education.feedbacksystem.user.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewCaseService {

    private final ComplaintRepository complaintRepository;
    private final ComplaintAssignmentRepository complaintAssignmentRepository;
    private final InspectionReportRepository inspectionReportRepository;
    private final UserRepository userRepository;

    public ComplaintAssignmentResponse assignComplaint(
            CustomUserDetails currentUser,
            CreateComplaintAssignmentRequest request
    ) {
        User assignedBy = getUser(currentUser.getUserId());
        validateCanAssign(assignedBy);

        Complaint complaint = getComplaint(request.getComplaintId());
        ensureComplaintAccess(assignedBy, complaint);

        User assignedTo = getUser(request.getAssignedToUserId());
        validateAssignmentTarget(assignedBy, assignedTo, complaint);

        if (ComplaintWorkflowPolicy.canTransition(complaint.getStatus(), ComplaintStatus.UNDER_REVIEW)
                && complaint.getStatus() == ComplaintStatus.SUBMITTED) {
            complaint.setStatus(ComplaintStatus.UNDER_REVIEW);
            complaintRepository.save(complaint);
        }

        ComplaintAssignment assignment = new ComplaintAssignment();
        assignment.setComplaint(complaint);
        assignment.setAssignedBy(assignedBy);
        assignment.setAssignedTo(assignedTo);
        assignment.setStatus(ComplaintAssignmentStatus.ASSIGNED);
        assignment.setNotes(request.getNotes().trim());
        assignment.setAssignedAt(LocalDateTime.now());
        return toAssignmentResponse(complaintAssignmentRepository.save(assignment));
    }

    @Transactional(readOnly = true)
    public PagedResponse<ComplaintAssignmentResponse> getMyAssignments(
            CustomUserDetails currentUser,
            ComplaintAssignmentStatus status,
            int page,
            int size
    ) {
        User user = getUser(currentUser.getUserId());
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by(Sort.Direction.DESC, "assignedAt"));

        Page<ComplaintAssignment> assignments = status == null
                ? complaintAssignmentRepository.findByAssignedToId(user.getId(), pageable)
                : complaintAssignmentRepository.findByAssignedToIdAndStatus(user.getId(), status, pageable);

        return PagedResponse.<ComplaintAssignmentResponse>builder()
                .content(assignments.getContent().stream().map(this::toAssignmentResponse).toList())
                .page(assignments.getNumber())
                .size(assignments.getSize())
                .totalElements(assignments.getTotalElements())
                .totalPages(assignments.getTotalPages())
                .first(assignments.isFirst())
                .last(assignments.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public List<ComplaintAssignmentResponse> getAssignmentsForComplaint(CustomUserDetails currentUser, UUID complaintId) {
        User user = getUser(currentUser.getUserId());
        Complaint complaint = getComplaint(complaintId);
        ensureComplaintAccess(user, complaint);

        return complaintAssignmentRepository.findByComplaintIdOrderByAssignedAtDesc(complaintId).stream()
                .map(this::toAssignmentResponse)
                .toList();
    }

    public InspectionReportResponse createInspectionReport(
            CustomUserDetails currentUser,
            CreateInspectionReportRequest request
    ) {
        User reviewer = getUser(currentUser.getUserId());
        validateCanReview(reviewer);

        Complaint complaint = getComplaint(request.getComplaintId());
        ensureComplaintAccess(reviewer, complaint);
        validateInspectionRequest(request);

        ComplaintStatus targetStatus = switch (request.getDecision()) {
            case VERIFIED -> ComplaintStatus.VERIFIED;
            case REJECTED -> ComplaintStatus.REJECTED;
            case MORE_EVIDENCE_REQUIRED -> ComplaintStatus.EVIDENCE_REQUESTED;
        };

        if (!ComplaintWorkflowPolicy.canTransition(complaint.getStatus(), targetStatus)) {
            throw new BadRequestException(
                    "Invalid complaint status transition from " + complaint.getStatus().name() + " to " + targetStatus.name() + "."
            );
        }

        InspectionReport report = new InspectionReport();
        report.setComplaint(complaint);
        report.setReviewer(reviewer);
        report.setDecision(request.getDecision());
        report.setRecommendedAction(request.getRecommendedAction());
        report.setFindingSummary(request.getFindingSummary().trim());
        report.setInternalNotes(normalize(request.getInternalNotes()));
        report.setSubmittedAt(LocalDateTime.now());
        report = inspectionReportRepository.save(report);

        complaint.setStatus(targetStatus);
        complaintRepository.save(complaint);

        complaintAssignmentRepository.findByComplaintIdOrderByAssignedAtDesc(complaint.getId()).stream()
                .findFirst()
                .ifPresent(assignment -> {
                    assignment.setStatus(ComplaintAssignmentStatus.COMPLETED);
                    complaintAssignmentRepository.save(assignment);
                });

        return toInspectionReportResponse(report);
    }

    @Transactional(readOnly = true)
    public List<InspectionReportResponse> getInspectionReports(CustomUserDetails currentUser, UUID complaintId) {
        User user = getUser(currentUser.getUserId());
        Complaint complaint = getComplaint(complaintId);
        ensureComplaintAccess(user, complaint);

        return inspectionReportRepository.findByComplaintIdOrderBySubmittedAtDesc(complaintId).stream()
                .map(this::toInspectionReportResponse)
                .toList();
    }

    private void validateCanAssign(User user) {
        if (!(user.getRole() == UserRole.STATE_ADMIN
                || user.getRole() == UserRole.STATE_REVIEW_TEAM
                || user.getRole() == UserRole.REVIEW_SUPERVISOR
                || user.getRole() == UserRole.SUPER_ADMIN)) {
            throw new BadRequestException("Current user is not allowed to assign complaints.");
        }
    }

    private void validateCanReview(User user) {
        if (!(user.getRole() == UserRole.STATE_REVIEW_TEAM
                || user.getRole() == UserRole.REVIEW_SUPERVISOR
                || user.getRole() == UserRole.STATE_ADMIN
                || user.getRole() == UserRole.SUPER_ADMIN)) {
            throw new BadRequestException("Current user is not allowed to submit inspection reports.");
        }
    }

    private void validateAssignmentTarget(User assignedBy, User assignedTo, Complaint complaint) {
        if (!(assignedTo.getRole() == UserRole.STATE_REVIEW_TEAM || assignedTo.getRole() == UserRole.REVIEW_SUPERVISOR)) {
            throw new BadRequestException("Complaint can only be assigned to a state review team member or review supervisor.");
        }

        ensureComplaintAccess(assignedTo, complaint);
        ensureComplaintAccess(assignedBy, complaint);
    }

    private void validateInspectionRequest(CreateInspectionReportRequest request) {
        if (request.getDecision() == InspectionDecision.VERIFIED && request.getRecommendedAction() == null) {
            throw new BadRequestException("Recommended action is required when the complaint is verified.");
        }
        if (request.getDecision() != InspectionDecision.VERIFIED && request.getRecommendedAction() != null) {
            throw new BadRequestException("Recommended action can only be provided for verified complaints.");
        }
        if (request.getDecision() == InspectionDecision.MORE_EVIDENCE_REQUIRED && request.getInternalNotes() == null) {
            throw new BadRequestException("Internal notes are required when more evidence is requested.");
        }
    }

    private Complaint getComplaint(UUID complaintId) {
        return complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found."));
    }

    private User getUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private ComplaintAssignmentResponse toAssignmentResponse(ComplaintAssignment assignment) {
        return ComplaintAssignmentResponse.builder()
                .id(assignment.getId())
                .complaintId(assignment.getComplaint().getId())
                .assignedById(assignment.getAssignedBy().getId())
                .assignedByName(assignment.getAssignedBy().getFullName())
                .assignedToId(assignment.getAssignedTo().getId())
                .assignedToName(assignment.getAssignedTo().getFullName())
                .status(assignment.getStatus())
                .notes(assignment.getNotes())
                .assignedAt(assignment.getAssignedAt())
                .createdAt(assignment.getCreatedAt())
                .updatedAt(assignment.getUpdatedAt())
                .build();
    }

    private InspectionReportResponse toInspectionReportResponse(InspectionReport report) {
        return InspectionReportResponse.builder()
                .id(report.getId())
                .complaintId(report.getComplaint().getId())
                .reviewerId(report.getReviewer().getId())
                .reviewerName(report.getReviewer().getFullName())
                .decision(report.getDecision())
                .recommendedAction(report.getRecommendedAction())
                .findingSummary(report.getFindingSummary())
                .internalNotes(report.getInternalNotes())
                .submittedAt(report.getSubmittedAt())
                .createdAt(report.getCreatedAt())
                .updatedAt(report.getUpdatedAt())
                .build();
    }

    private void ensureComplaintAccess(User user, Complaint complaint) {
        if (user.getRole() == null) {
            throw new BadRequestException("User role is required.");
        }

        boolean canAccess = switch (user.getRole()) {
            case SUPER_ADMIN -> true;
            case STATE_ADMIN, STATE_REVIEW_TEAM, REVIEW_SUPERVISOR -> user.getState() != null
                    && user.getState().getId().equals(complaint.getTeacher().getCollege().getUniversity().getState().getId());
            case UNIVERSITY_ADMIN -> user.getUniversity() != null
                    && user.getUniversity().getId().equals(complaint.getTeacher().getCollege().getUniversity().getId());
            case COLLEGE_ADMIN -> user.getCollege() != null
                    && user.getCollege().getId().equals(complaint.getTeacher().getCollege().getId());
            default -> false;
        };

        if (!canAccess) {
            throw new AccessDeniedException("You are not allowed to access this complaint.");
        }
    }
}
