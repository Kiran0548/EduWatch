package com.education.feedbacksystem.student.controller;

import com.education.feedbacksystem.academic.service.AcademicService;
import com.education.feedbacksystem.common.dto.ApiResponse;
import com.education.feedbacksystem.security.CustomUserDetails;
import com.education.feedbacksystem.student.dto.BulkCreateStudentsResponse;
import com.education.feedbacksystem.student.dto.CreateStudentRequest;
import com.education.feedbacksystem.student.dto.StudentResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
public class StudentController {

    private final AcademicService academicService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'TEACHER')")
    public ApiResponse<StudentResponse> createStudent(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody CreateStudentRequest request
    ) {
        return ApiResponse.success("Student created successfully.", academicService.createStudent(currentUser, request));
    }

    @PostMapping("/bulk")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'TEACHER')")
    public ApiResponse<BulkCreateStudentsResponse> bulkCreateStudents(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "collegeId", required = false) UUID collegeId
    ) {
        return ApiResponse.success(
                "Student accounts imported successfully.",
                academicService.bulkCreateStudents(currentUser, file, collegeId)
        );
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<StudentResponse> getMyProfile(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success("Student profile fetched successfully.", academicService.getStudentByUserId(currentUser));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR')")
    public ApiResponse<List<StudentResponse>> getStudents(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success("Students fetched successfully.", academicService.getStudents(currentUser));
    }

    @GetMapping("/{studentId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR')")
    public ApiResponse<StudentResponse> getStudent(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID studentId
    ) {
        return ApiResponse.success("Student fetched successfully.", academicService.getStudent(currentUser, studentId));
    }

    @DeleteMapping("/{studentId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<Void> deleteStudent(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID studentId
    ) {
        academicService.deleteStudent(currentUser, studentId);
        return ApiResponse.success("Student deleted successfully.");
    }
}
