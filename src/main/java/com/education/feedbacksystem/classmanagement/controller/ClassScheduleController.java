package com.education.feedbacksystem.classmanagement.controller;

import com.education.feedbacksystem.academic.service.AcademicService;
import com.education.feedbacksystem.classmanagement.dto.ClassScheduleResponse;
import com.education.feedbacksystem.classmanagement.dto.CreateClassScheduleRequest;
import com.education.feedbacksystem.classmanagement.dto.UpdateClassScheduleRequest;
import com.education.feedbacksystem.common.dto.ApiResponse;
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
@RequestMapping("/api/v1/class-schedules")
@RequiredArgsConstructor
public class ClassScheduleController {

    private final AcademicService academicService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN')")
    public ApiResponse<ClassScheduleResponse> createClassSchedule(@Valid @RequestBody CreateClassScheduleRequest request) {
        return ApiResponse.success("Class schedule created successfully.", academicService.createClassSchedule(request));
    }

    @PutMapping("/{classScheduleId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN')")
    public ApiResponse<ClassScheduleResponse> updateClassSchedule(
            @PathVariable UUID classScheduleId,
            @Valid @RequestBody UpdateClassScheduleRequest request
    ) {
        return ApiResponse.success("Class schedule updated successfully.", academicService.updateClassSchedule(classScheduleId, request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR', 'TEACHER', 'STUDENT')")
    public ApiResponse<List<ClassScheduleResponse>> getClassSchedules(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success("Class schedules fetched successfully.", academicService.getClassSchedules(currentUser));
    }

    @GetMapping("/{classScheduleId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR', 'TEACHER', 'STUDENT')")
    public ApiResponse<ClassScheduleResponse> getClassSchedule(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID classScheduleId
    ) {
        return ApiResponse.success("Class schedule fetched successfully.", academicService.getClassSchedule(currentUser, classScheduleId));
    }
}
