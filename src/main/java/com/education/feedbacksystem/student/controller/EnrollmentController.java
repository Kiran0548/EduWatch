package com.education.feedbacksystem.student.controller;

import com.education.feedbacksystem.academic.service.AcademicService;
import com.education.feedbacksystem.common.dto.ApiResponse;
import com.education.feedbacksystem.security.CustomUserDetails;
import com.education.feedbacksystem.student.dto.CreateEnrollmentRequest;
import com.education.feedbacksystem.student.dto.EnrollmentResponse;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final AcademicService academicService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN')")
    public ApiResponse<EnrollmentResponse> createEnrollment(@Valid @RequestBody CreateEnrollmentRequest request) {
        return ApiResponse.success("Enrollment created successfully.", academicService.createEnrollment(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR', 'STUDENT')")
    public ApiResponse<List<EnrollmentResponse>> getEnrollments(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success("Enrollments fetched successfully.", academicService.getEnrollments(currentUser));
    }
}
