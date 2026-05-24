package com.education.feedbacksystem.teacher.controller;

import com.education.feedbacksystem.academic.service.AcademicService;
import com.education.feedbacksystem.common.dto.ApiResponse;
import com.education.feedbacksystem.security.CustomUserDetails;
import com.education.feedbacksystem.teacher.dto.CreateTeacherRequest;
import com.education.feedbacksystem.teacher.dto.TeacherResponse;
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
@RequestMapping("/api/v1/teachers")
@RequiredArgsConstructor
public class TeacherController {

    private final AcademicService academicService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN')")
    public ApiResponse<TeacherResponse> createTeacher(@Valid @RequestBody CreateTeacherRequest request) {
        return ApiResponse.success("Teacher created successfully.", academicService.createTeacher(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR', 'TEACHER', 'STUDENT')")
    public ApiResponse<List<TeacherResponse>> getTeachers(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success("Teachers fetched successfully.", academicService.getTeachers(currentUser));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('TEACHER')")
    public ApiResponse<TeacherResponse> getMyProfile(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success("Teacher profile fetched successfully.", academicService.getTeacherByUserId(currentUser));
    }

    @GetMapping("/{teacherId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR', 'TEACHER', 'STUDENT')")
    public ApiResponse<TeacherResponse> getTeacher(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID teacherId
    ) {
        return ApiResponse.success("Teacher fetched successfully.", academicService.getTeacher(currentUser, teacherId));
    }
}
