package com.education.feedbacksystem.complaint.controller;

import com.education.feedbacksystem.common.dto.ApiResponse;
import com.education.feedbacksystem.common.dto.PagedResponse;
import com.education.feedbacksystem.complaint.dto.ComplaintAttachmentResponse;
import com.education.feedbacksystem.complaint.dto.ComplaintFilterRequest;
import com.education.feedbacksystem.complaint.dto.ComplaintResponse;
import com.education.feedbacksystem.complaint.dto.CreateComplaintRequest;
import com.education.feedbacksystem.complaint.dto.PublicComplaintResponse;
import com.education.feedbacksystem.complaint.dto.UpdateComplaintStatusRequest;
import com.education.feedbacksystem.complaint.service.ComplaintService;
import com.education.feedbacksystem.security.CustomUserDetails;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/complaints")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<ComplaintResponse> submitComplaint(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody CreateComplaintRequest request
    ) {
        return ApiResponse.success("Complaint submitted successfully.", complaintService.submitComplaint(currentUser, request));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<List<ComplaintResponse>> getMyComplaints(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success("Complaints fetched successfully.", complaintService.getMyComplaints(currentUser));
    }

    @GetMapping("/my/{complaintId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<ComplaintResponse> getMyComplaint(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID complaintId
    ) {
        return ApiResponse.success("Complaint fetched successfully.", complaintService.getComplaintForStudent(currentUser, complaintId));
    }

    @GetMapping("/public")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<List<PublicComplaintResponse>> getPublicComplaints(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam(required = false) UUID collegeId,
            @RequestParam(required = false) UUID teacherId,
            @RequestParam(defaultValue = "20") int limit
    ) {
        return ApiResponse.success(
                "Public complaints fetched successfully.",
                complaintService.getPublicComplaints(currentUser, collegeId, teacherId, limit)
        );
    }

    @GetMapping("/public/{complaintId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<PublicComplaintResponse> getPublicComplaint(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID complaintId
    ) {
        return ApiResponse.success(
                "Public complaint fetched successfully.",
                complaintService.getPublicComplaint(currentUser, complaintId)
        );
    }

    @PostMapping("/my/{complaintId}/attachments")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<ComplaintAttachmentResponse> uploadMyAttachment(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID complaintId,
            @RequestParam("file") MultipartFile file
    ) {
        return ApiResponse.success(
                "Complaint attachment uploaded successfully.",
                complaintService.addAttachmentForStudent(currentUser, complaintId, file)
        );
    }

    @GetMapping("/my/{complaintId}/attachments")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<List<ComplaintAttachmentResponse>> getMyAttachments(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID complaintId
    ) {
        return ApiResponse.success(
                "Complaint attachments fetched successfully.",
                complaintService.getMyAttachments(currentUser, complaintId)
        );
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR')")
    public ApiResponse<PagedResponse<ComplaintResponse>> getAllComplaints(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            ComplaintFilterRequest filter
    ) {
        return ApiResponse.success("Complaints fetched successfully.", complaintService.getComplaintQueue(currentUser, filter));
    }

    @GetMapping("/{complaintId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR')")
    public ApiResponse<ComplaintResponse> getComplaint(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID complaintId
    ) {
        return ApiResponse.success("Complaint fetched successfully.", complaintService.getComplaint(currentUser, complaintId));
    }

    @PostMapping("/{complaintId}/attachments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR')")
    public ApiResponse<ComplaintAttachmentResponse> uploadAttachment(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID complaintId,
            @RequestParam("file") MultipartFile file
    ) {
        return ApiResponse.success(
                "Complaint attachment uploaded successfully.",
                complaintService.addAttachmentForReviewer(currentUser, complaintId, file)
        );
    }

    @GetMapping("/{complaintId}/attachments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR')")
    public ApiResponse<List<ComplaintAttachmentResponse>> getAttachments(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID complaintId
    ) {
        return ApiResponse.success(
                "Complaint attachments fetched successfully.",
                complaintService.getAttachments(currentUser, complaintId)
        );
    }

    @PatchMapping("/{complaintId}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR')")
    public ApiResponse<ComplaintResponse> updateComplaintStatus(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID complaintId,
            @Valid @RequestBody UpdateComplaintStatusRequest request
    ) {
        return ApiResponse.success(
                "Complaint status updated successfully.",
                complaintService.updateComplaintStatus(currentUser, complaintId, request)
        );
    }
}
