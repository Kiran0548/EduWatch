package com.education.feedbacksystem.review.service;

import com.education.feedbacksystem.action.dto.ActionTakenResponse;
import com.education.feedbacksystem.action.dto.CreateActionTakenRequest;
import com.education.feedbacksystem.action.entity.ActionTaken;
import com.education.feedbacksystem.action.repository.ActionTakenRepository;
import com.education.feedbacksystem.common.enums.ComplaintStatus;
import com.education.feedbacksystem.common.exception.BadRequestException;
import com.education.feedbacksystem.common.exception.ResourceNotFoundException;
import com.education.feedbacksystem.complaint.entity.Complaint;
import com.education.feedbacksystem.complaint.entity.ComplaintStatusHistory;
import com.education.feedbacksystem.complaint.repository.ComplaintRepository;
import com.education.feedbacksystem.complaint.repository.ComplaintStatusHistoryRepository;
import com.education.feedbacksystem.complaint.service.ComplaintWorkflowPolicy;
import com.education.feedbacksystem.evidence.dto.CameraAccessLogResponse;
import com.education.feedbacksystem.evidence.dto.CreateCameraAccessLogDto;
import com.education.feedbacksystem.evidence.dto.CreateEvidenceRequestDto;
import com.education.feedbacksystem.evidence.dto.EvidenceRequestResponse;
import com.education.feedbacksystem.evidence.dto.UpdateEvidenceRequestDto;
import com.education.feedbacksystem.evidence.entity.CameraAccessLog;
import com.education.feedbacksystem.evidence.entity.EvidenceRequest;
import com.education.feedbacksystem.evidence.repository.CameraAccessLogRepository;
import com.education.feedbacksystem.evidence.repository.EvidenceRequestRepository;
import com.education.feedbacksystem.facility.entity.Camera;
import com.education.feedbacksystem.facility.service.FacilityService;
import com.education.feedbacksystem.security.CustomUserDetails;
import com.education.feedbacksystem.user.entity.User;
import com.education.feedbacksystem.user.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewWorkflowService {

    private final ComplaintRepository complaintRepository;
    private final ComplaintStatusHistoryRepository complaintStatusHistoryRepository;
    private final EvidenceRequestRepository evidenceRequestRepository;
    private final CameraAccessLogRepository cameraAccessLogRepository;
    private final ActionTakenRepository actionTakenRepository;
    private final UserRepository userRepository;
    private final FacilityService facilityService;

    public EvidenceRequestResponse createEvidenceRequest(CustomUserDetails currentUser, CreateEvidenceRequestDto request) {
        if (!request.getRequestedEndTime().isAfter(request.getRequestedStartTime())) {
            throw new BadRequestException("Requested end time must be after start time.");
        }

        Complaint complaint = getComplaint(request.getComplaintId());
        User reviewer = getUser(currentUser.getUserId());
        ensureComplaintAccess(reviewer, complaint);
        ensureComplaintTransitionAllowed(complaint.getStatus(), ComplaintStatus.EVIDENCE_REQUESTED);
        Camera camera = facilityService.getCameraEntity(request.getCameraId());
        validateEvidenceCamera(complaint, camera);

        EvidenceRequest evidenceRequest = new EvidenceRequest();
        evidenceRequest.setComplaint(complaint);
        evidenceRequest.setRequestedBy(reviewer);
        evidenceRequest.setCamera(camera);
        evidenceRequest.setRequestedStartTime(request.getRequestedStartTime());
        evidenceRequest.setRequestedEndTime(request.getRequestedEndTime());

        evidenceRequest = evidenceRequestRepository.save(evidenceRequest);

        if (complaint.getStatus() != ComplaintStatus.EVIDENCE_REQUESTED) {
            complaint.setStatus(ComplaintStatus.EVIDENCE_REQUESTED);
            complaintRepository.save(complaint);
            createComplaintHistory(complaint, ComplaintStatus.EVIDENCE_REQUESTED, "Evidence requested for complaint review.", reviewer);
        }

        return toEvidenceRequestResponse(evidenceRequest);
    }

    @Transactional(readOnly = true)
    public List<EvidenceRequestResponse> getEvidenceRequests(CustomUserDetails currentUser) {
        User user = getUser(currentUser.getUserId());
        return evidenceRequestRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(request -> canAccessComplaint(user, request.getComplaint()))
                .map(this::toEvidenceRequestResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EvidenceRequestResponse getEvidenceRequest(CustomUserDetails currentUser, UUID evidenceRequestId) {
        User user = getUser(currentUser.getUserId());
        EvidenceRequest evidenceRequest = getEvidenceRequestEntity(evidenceRequestId);
        ensureComplaintAccess(user, evidenceRequest.getComplaint());
        return toEvidenceRequestResponse(evidenceRequest);
    }

    public EvidenceRequestResponse updateEvidenceRequest(
            CustomUserDetails currentUser,
            UUID evidenceRequestId,
            UpdateEvidenceRequestDto request
    ) {
        EvidenceRequest evidenceRequest = getEvidenceRequestEntity(evidenceRequestId);
        User reviewer = getUser(currentUser.getUserId());
        ensureComplaintAccess(reviewer, evidenceRequest.getComplaint());

        evidenceRequest.setApprovalStatus(request.getApprovalStatus());
        evidenceRequest.setReviewNotes(normalize(request.getReviewNotes()));
        evidenceRequest.setReviewedAt(LocalDateTime.now());
        evidenceRequest = evidenceRequestRepository.save(evidenceRequest);

        Complaint complaint = evidenceRequest.getComplaint();
        if (request.getApprovalStatus().name().equals("REVIEWED")) {
            ensureComplaintTransitionAllowed(complaint.getStatus(), ComplaintStatus.UNDER_REVIEW);
            complaint.setStatus(ComplaintStatus.UNDER_REVIEW);
            complaintRepository.save(complaint);
            createComplaintHistory(complaint, ComplaintStatus.UNDER_REVIEW, "Evidence review completed.", reviewer);
        }

        return toEvidenceRequestResponse(evidenceRequest);
    }

    public CameraAccessLogResponse createCameraAccessLog(CustomUserDetails currentUser, CreateCameraAccessLogDto request) {
        EvidenceRequest evidenceRequest = getEvidenceRequestEntity(request.getEvidenceRequestId());
        User user = getUser(currentUser.getUserId());
        ensureComplaintAccess(user, evidenceRequest.getComplaint());

        CameraAccessLog log = new CameraAccessLog();
        log.setEvidenceRequest(evidenceRequest);
        log.setAccessedBy(user);
        log.setPurpose(request.getPurpose().trim());

        return toCameraAccessLogResponse(cameraAccessLogRepository.save(log));
    }

    @Transactional(readOnly = true)
    public List<CameraAccessLogResponse> getCameraAccessLogs(CustomUserDetails currentUser, UUID evidenceRequestId) {
        User user = getUser(currentUser.getUserId());
        EvidenceRequest evidenceRequest = getEvidenceRequestEntity(evidenceRequestId);
        ensureComplaintAccess(user, evidenceRequest.getComplaint());
        return cameraAccessLogRepository.findByEvidenceRequestIdOrderByCreatedAtDesc(evidenceRequestId).stream()
                .map(this::toCameraAccessLogResponse)
                .toList();
    }

    public ActionTakenResponse createActionTaken(CustomUserDetails currentUser, CreateActionTakenRequest request) {
        Complaint complaint = getComplaint(request.getComplaintId());
        User approver = getUser(currentUser.getUserId());
        ensureComplaintAccess(approver, complaint);
        ensureComplaintTransitionAllowed(complaint.getStatus(), ComplaintStatus.ACTION_TAKEN);

        ActionTaken actionTaken = new ActionTaken();
        actionTaken.setComplaint(complaint);
        actionTaken.setActionType(request.getActionType());
        actionTaken.setDescription(normalize(request.getDescription()));
        actionTaken.setApprovedBy(approver);
        actionTaken.setActionDate(LocalDateTime.now());
        actionTaken = actionTakenRepository.save(actionTaken);

        complaint.setStatus(ComplaintStatus.ACTION_TAKEN);
        complaintRepository.save(complaint);
        createComplaintHistory(complaint, ComplaintStatus.ACTION_TAKEN, "Action recorded against complaint.", approver);

        return toActionTakenResponse(actionTaken);
    }

    @Transactional(readOnly = true)
    public List<ActionTakenResponse> getActionsByComplaint(CustomUserDetails currentUser, UUID complaintId) {
        User user = getUser(currentUser.getUserId());
        Complaint complaint = getComplaint(complaintId);
        ensureComplaintAccess(user, complaint);
        return actionTakenRepository.findByComplaintIdOrderByActionDateDesc(complaintId).stream()
                .map(this::toActionTakenResponse)
                .toList();
    }

    private Complaint getComplaint(UUID complaintId) {
        return complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found."));
    }

    private EvidenceRequest getEvidenceRequestEntity(UUID evidenceRequestId) {
        return evidenceRequestRepository.findById(evidenceRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Evidence request not found."));
    }

    private User getUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private void createComplaintHistory(Complaint complaint, ComplaintStatus status, String remarks, User updatedBy) {
        ComplaintStatusHistory history = new ComplaintStatusHistory();
        history.setComplaint(complaint);
        history.setStatus(status);
        history.setRemarks(remarks);
        history.setUpdatedBy(updatedBy);
        complaintStatusHistoryRepository.save(history);
    }

    private EvidenceRequestResponse toEvidenceRequestResponse(EvidenceRequest evidenceRequest) {
        List<CameraAccessLogResponse> accessLogs = evidenceRequest.getAccessLogs().stream()
                .map(this::toCameraAccessLogResponse)
                .toList();

        return EvidenceRequestResponse.builder()
                .id(evidenceRequest.getId())
                .complaintId(evidenceRequest.getComplaint().getId())
                .requestedById(evidenceRequest.getRequestedBy().getId())
                .requestedByName(evidenceRequest.getRequestedBy().getFullName())
                .cameraId(evidenceRequest.getCamera().getId())
                .cameraCode(evidenceRequest.getCamera().getCameraCode())
                .classroomId(evidenceRequest.getCamera().getClassroom().getId())
                .classroomDisplayName(evidenceRequest.getCamera().getClassroom().getDisplayName())
                .requestedStartTime(evidenceRequest.getRequestedStartTime())
                .requestedEndTime(evidenceRequest.getRequestedEndTime())
                .approvalStatus(evidenceRequest.getApprovalStatus())
                .reviewNotes(evidenceRequest.getReviewNotes())
                .reviewedAt(evidenceRequest.getReviewedAt())
                .createdAt(evidenceRequest.getCreatedAt())
                .updatedAt(evidenceRequest.getUpdatedAt())
                .accessLogs(accessLogs)
                .build();
    }

    private CameraAccessLogResponse toCameraAccessLogResponse(CameraAccessLog log) {
        return CameraAccessLogResponse.builder()
                .id(log.getId())
                .evidenceRequestId(log.getEvidenceRequest().getId())
                .cameraId(log.getEvidenceRequest().getCamera().getId())
                .cameraCode(log.getEvidenceRequest().getCamera().getCameraCode())
                .accessedById(log.getAccessedBy().getId())
                .accessedByName(log.getAccessedBy().getFullName())
                .purpose(log.getPurpose())
                .createdAt(log.getCreatedAt())
                .build();
    }

    private ActionTakenResponse toActionTakenResponse(ActionTaken actionTaken) {
        return ActionTakenResponse.builder()
                .id(actionTaken.getId())
                .complaintId(actionTaken.getComplaint().getId())
                .actionType(actionTaken.getActionType())
                .description(actionTaken.getDescription())
                .approvedById(actionTaken.getApprovedBy().getId())
                .approvedByName(actionTaken.getApprovedBy().getFullName())
                .actionDate(actionTaken.getActionDate())
                .createdAt(actionTaken.getCreatedAt())
                .updatedAt(actionTaken.getUpdatedAt())
                .build();
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private void validateEvidenceCamera(Complaint complaint, Camera camera) {
        if (!camera.getClassroom().getCollege().getId().equals(complaint.getTeacher().getCollege().getId())) {
            throw new BadRequestException("Camera does not belong to the complaint college.");
        }

        if (complaint.getClassSchedule() != null
                && complaint.getClassSchedule().getClassroom() != null
                && !camera.getClassroom().getId().equals(complaint.getClassSchedule().getClassroom().getId())) {
            throw new BadRequestException("Selected camera does not belong to the complaint classroom.");
        }
    }

    private void ensureComplaintAccess(User user, Complaint complaint) {
        if (!canAccessComplaint(user, complaint)) {
            throw new AccessDeniedException("You are not allowed to access this complaint.");
        }
    }

    private void ensureComplaintTransitionAllowed(ComplaintStatus currentStatus, ComplaintStatus nextStatus) {
        if (!ComplaintWorkflowPolicy.canTransition(currentStatus, nextStatus)) {
            throw new BadRequestException(
                    "Invalid complaint status transition from " + currentStatus.name() + " to " + nextStatus.name() + "."
            );
        }
    }

    private boolean canAccessComplaint(User user, Complaint complaint) {
        return switch (user.getRole()) {
            case SUPER_ADMIN -> true;
            case STATE_ADMIN -> user.getState() != null
                    && user.getState().getId().equals(complaint.getTeacher().getCollege().getUniversity().getState().getId());
            case STATE_REVIEW_TEAM, REVIEW_SUPERVISOR -> user.getState() != null
                    && user.getState().getId().equals(complaint.getTeacher().getCollege().getUniversity().getState().getId());
            case UNIVERSITY_ADMIN -> user.getUniversity() != null
                    && user.getUniversity().getId().equals(complaint.getTeacher().getCollege().getUniversity().getId());
            case COLLEGE_ADMIN -> user.getCollege() != null
                    && user.getCollege().getId().equals(complaint.getTeacher().getCollege().getId());
            default -> false;
        };
    }
}
