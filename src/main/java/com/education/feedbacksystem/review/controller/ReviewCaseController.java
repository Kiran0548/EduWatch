package com.education.feedbacksystem.review.controller;

import com.education.feedbacksystem.common.dto.ApiResponse;
import com.education.feedbacksystem.common.dto.PagedResponse;
import com.education.feedbacksystem.common.enums.ComplaintAssignmentStatus;
import com.education.feedbacksystem.review.dto.ComplaintAssignmentResponse;
import com.education.feedbacksystem.review.dto.CreateComplaintAssignmentRequest;
import com.education.feedbacksystem.review.dto.CreateInspectionReportRequest;
import com.education.feedbacksystem.review.dto.InspectionReportResponse;
import com.education.feedbacksystem.review.service.ReviewCaseService;
import com.education.feedbacksystem.security.CustomUserDetails;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/review")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR')")
public class ReviewCaseController {

    private final ReviewCaseService reviewCaseService;

    @PostMapping("/assignments")
    public ApiResponse<ComplaintAssignmentResponse> assignComplaint(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody CreateComplaintAssignmentRequest request
    ) {
        return ApiResponse.success("Complaint assigned successfully.", reviewCaseService.assignComplaint(currentUser, request));
    }

    @GetMapping("/assignments/my")
    public ApiResponse<PagedResponse<ComplaintAssignmentResponse>> getMyAssignments(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam(required = false) ComplaintAssignmentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.success("Assignments fetched successfully.", reviewCaseService.getMyAssignments(currentUser, status, page, size));
    }

    @GetMapping("/complaints/{complaintId}/assignments")
    public ApiResponse<List<ComplaintAssignmentResponse>> getAssignmentsForComplaint(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID complaintId
    ) {
        return ApiResponse.success(
                "Complaint assignments fetched successfully.",
                reviewCaseService.getAssignmentsForComplaint(currentUser, complaintId)
        );
    }

    @PostMapping("/inspection-reports")
    public ApiResponse<InspectionReportResponse> createInspectionReport(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody CreateInspectionReportRequest request
    ) {
        return ApiResponse.success(
                "Inspection report created successfully.",
                reviewCaseService.createInspectionReport(currentUser, request)
        );
    }

    @GetMapping("/complaints/{complaintId}/inspection-reports")
    public ApiResponse<List<InspectionReportResponse>> getInspectionReports(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID complaintId
    ) {
        return ApiResponse.success(
                "Inspection reports fetched successfully.",
                reviewCaseService.getInspectionReports(currentUser, complaintId)
        );
    }
}
