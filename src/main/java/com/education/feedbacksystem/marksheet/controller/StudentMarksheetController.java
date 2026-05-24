package com.education.feedbacksystem.marksheet.controller;

import com.education.feedbacksystem.academic.service.AcademicService;
import com.education.feedbacksystem.common.dto.ApiResponse;
import com.education.feedbacksystem.marksheet.dto.StudentMarksheetResponse;
import com.education.feedbacksystem.marksheet.dto.UpsertStudentMarksheetRequest;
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
@RequestMapping("/api/v1/marksheets")
@RequiredArgsConstructor
public class StudentMarksheetController {

    private final AcademicService academicService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN')")
    public ApiResponse<StudentMarksheetResponse> upsertMarksheet(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody UpsertStudentMarksheetRequest request
    ) {
        return ApiResponse.success("Student marksheet saved successfully.", academicService.upsertStudentMarksheet(currentUser, request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR', 'STUDENT')")
    public ApiResponse<List<StudentMarksheetResponse>> getMarksheets(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam(required = false) UUID studentId
    ) {
        return ApiResponse.success("Student marksheets fetched successfully.", academicService.getStudentMarksheets(currentUser, studentId));
    }

    @GetMapping("/{marksheetId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR', 'STUDENT')")
    public ApiResponse<StudentMarksheetResponse> getMarksheet(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID marksheetId
    ) {
        return ApiResponse.success("Student marksheet fetched successfully.", academicService.getStudentMarksheet(currentUser, marksheetId));
    }
}
