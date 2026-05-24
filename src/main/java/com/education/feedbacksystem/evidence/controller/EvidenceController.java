package com.education.feedbacksystem.evidence.controller;

import com.education.feedbacksystem.common.dto.ApiResponse;
import com.education.feedbacksystem.evidence.dto.CameraAccessLogResponse;
import com.education.feedbacksystem.evidence.dto.CreateCameraAccessLogDto;
import com.education.feedbacksystem.evidence.dto.CreateEvidenceRequestDto;
import com.education.feedbacksystem.evidence.dto.EvidenceRequestResponse;
import com.education.feedbacksystem.evidence.dto.UpdateEvidenceRequestDto;
import com.education.feedbacksystem.review.service.ReviewWorkflowService;
import com.education.feedbacksystem.security.CustomUserDetails;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/evidence")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR')")
public class EvidenceController {

    private final ReviewWorkflowService reviewWorkflowService;

    @PostMapping("/requests")
    public ApiResponse<EvidenceRequestResponse> createEvidenceRequest(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody CreateEvidenceRequestDto request
    ) {
        return ApiResponse.success(
                "Evidence request created successfully.",
                reviewWorkflowService.createEvidenceRequest(currentUser, request)
        );
    }

    @GetMapping("/requests")
    public ApiResponse<List<EvidenceRequestResponse>> getEvidenceRequests(
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ApiResponse.success("Evidence requests fetched successfully.", reviewWorkflowService.getEvidenceRequests(currentUser));
    }

    @GetMapping("/requests/{evidenceRequestId}")
    public ApiResponse<EvidenceRequestResponse> getEvidenceRequest(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID evidenceRequestId
    ) {
        return ApiResponse.success("Evidence request fetched successfully.", reviewWorkflowService.getEvidenceRequest(currentUser, evidenceRequestId));
    }

    @PatchMapping("/requests/{evidenceRequestId}")
    public ApiResponse<EvidenceRequestResponse> updateEvidenceRequest(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID evidenceRequestId,
            @Valid @RequestBody UpdateEvidenceRequestDto request
    ) {
        return ApiResponse.success(
                "Evidence request updated successfully.",
                reviewWorkflowService.updateEvidenceRequest(currentUser, evidenceRequestId, request)
        );
    }

    @PostMapping("/access-logs")
    public ApiResponse<CameraAccessLogResponse> createCameraAccessLog(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody CreateCameraAccessLogDto request
    ) {
        return ApiResponse.success(
                "Camera access log created successfully.",
                reviewWorkflowService.createCameraAccessLog(currentUser, request)
        );
    }

    @GetMapping("/access-logs")
    public ApiResponse<List<CameraAccessLogResponse>> getCameraAccessLogs(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam UUID evidenceRequestId
    ) {
        return ApiResponse.success(
                "Camera access logs fetched successfully.",
                reviewWorkflowService.getCameraAccessLogs(currentUser, evidenceRequestId)
        );
    }
}
