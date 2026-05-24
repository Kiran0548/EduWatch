package com.education.feedbacksystem.subject.controller;

import com.education.feedbacksystem.academic.service.AcademicService;
import com.education.feedbacksystem.common.dto.ApiResponse;
import com.education.feedbacksystem.security.CustomUserDetails;
import com.education.feedbacksystem.subject.dto.CreateSubjectRequest;
import com.education.feedbacksystem.subject.dto.SubjectResponse;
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
@RequestMapping("/api/v1/subjects")
@RequiredArgsConstructor
public class SubjectController {

    private final AcademicService academicService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN')")
    public ApiResponse<SubjectResponse> createSubject(@Valid @RequestBody CreateSubjectRequest request) {
        return ApiResponse.success("Subject created successfully.", academicService.createSubject(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR', 'TEACHER', 'STUDENT')")
    public ApiResponse<List<SubjectResponse>> getSubjects(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success("Subjects fetched successfully.", academicService.getSubjects(currentUser));
    }

    @GetMapping("/{subjectId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR', 'TEACHER', 'STUDENT')")
    public ApiResponse<SubjectResponse> getSubject(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID subjectId
    ) {
        return ApiResponse.success("Subject fetched successfully.", academicService.getSubject(currentUser, subjectId));
    }
}
