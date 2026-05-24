package com.education.feedbacksystem.institution.controller;

import com.education.feedbacksystem.common.dto.ApiResponse;
import com.education.feedbacksystem.institution.dto.CreateDepartmentRequest;
import com.education.feedbacksystem.institution.dto.DepartmentResponse;
import com.education.feedbacksystem.institution.service.InstitutionService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final InstitutionService institutionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN')")
    public ApiResponse<DepartmentResponse> createDepartment(@Valid @RequestBody CreateDepartmentRequest request) {
        return ApiResponse.success("Department created successfully.", institutionService.createDepartment(request));
    }

    @GetMapping
    public ApiResponse<List<DepartmentResponse>> getDepartments() {
        return ApiResponse.success("Departments fetched successfully.", institutionService.getDepartments());
    }

    @GetMapping("/{departmentId}")
    public ApiResponse<DepartmentResponse> getDepartment(@PathVariable UUID departmentId) {
        return ApiResponse.success("Department fetched successfully.", institutionService.getDepartment(departmentId));
    }
}
