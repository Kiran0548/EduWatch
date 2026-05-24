package com.education.feedbacksystem.action.controller;

import com.education.feedbacksystem.action.dto.ActionTakenResponse;
import com.education.feedbacksystem.action.dto.CreateActionTakenRequest;
import com.education.feedbacksystem.common.dto.ApiResponse;
import com.education.feedbacksystem.review.service.ReviewWorkflowService;
import com.education.feedbacksystem.security.CustomUserDetails;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/actions")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR')")
public class ActionController {

    private final ReviewWorkflowService reviewWorkflowService;

    @PostMapping
    public ApiResponse<ActionTakenResponse> createAction(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody CreateActionTakenRequest request
    ) {
        return ApiResponse.success(
                "Action recorded successfully.",
                reviewWorkflowService.createActionTaken(currentUser, request)
        );
    }

    @GetMapping
    public ApiResponse<List<ActionTakenResponse>> getActionsByComplaint(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam UUID complaintId
    ) {
        return ApiResponse.success(
                "Actions fetched successfully.",
                reviewWorkflowService.getActionsByComplaint(currentUser, complaintId)
        );
    }
}
