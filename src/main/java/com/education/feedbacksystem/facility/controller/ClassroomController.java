package com.education.feedbacksystem.facility.controller;

import com.education.feedbacksystem.common.dto.ApiResponse;
import com.education.feedbacksystem.facility.dto.ClassroomResponse;
import com.education.feedbacksystem.facility.dto.CreateClassroomRequest;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/classrooms")
@RequiredArgsConstructor
public class ClassroomController {

    private final FacilityService facilityService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN')")
    public ApiResponse<ClassroomResponse> createClassroom(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody CreateClassroomRequest request
    ) {
        return ApiResponse.success("Classroom created successfully.", facilityService.createClassroom(currentUser, request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR')")
    public ApiResponse<List<ClassroomResponse>> getClassrooms(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success("Classrooms fetched successfully.", facilityService.getClassrooms(currentUser));
    }

    @GetMapping("/{classroomId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR')")
    public ApiResponse<ClassroomResponse> getClassroom(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID classroomId
    ) {
        return ApiResponse.success("Classroom fetched successfully.", facilityService.getClassroom(currentUser, classroomId));
    }
}
