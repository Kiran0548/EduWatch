package com.education.feedbacksystem.facility.controller;

import com.education.feedbacksystem.common.dto.ApiResponse;
import com.education.feedbacksystem.facility.dto.CameraResponse;
import com.education.feedbacksystem.facility.dto.CreateCameraRequest;
import com.education.feedbacksystem.facility.dto.UpdateCameraRequest;
import com.education.feedbacksystem.facility.service.FacilityService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cameras")
@RequiredArgsConstructor
public class CameraController {

    private final FacilityService facilityService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN')")
    public ApiResponse<CameraResponse> createCamera(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody CreateCameraRequest request
    ) {
        return ApiResponse.success("Camera created successfully.", facilityService.createCamera(currentUser, request));
    }

    @PutMapping("/{cameraId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN')")
    public ApiResponse<CameraResponse> updateCamera(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID cameraId,
            @Valid @RequestBody UpdateCameraRequest request
    ) {
        return ApiResponse.success("Camera updated successfully.", facilityService.updateCamera(currentUser, cameraId, request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR')")
    public ApiResponse<List<CameraResponse>> getCameras(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success("Cameras fetched successfully.", facilityService.getCameras(currentUser));
    }

    @GetMapping("/{cameraId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR')")
    public ApiResponse<CameraResponse> getCamera(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID cameraId
    ) {
        return ApiResponse.success("Camera fetched successfully.", facilityService.getCamera(currentUser, cameraId));
    }
}
