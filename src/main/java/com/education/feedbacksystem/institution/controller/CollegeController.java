package com.education.feedbacksystem.institution.controller;

import com.education.feedbacksystem.common.dto.ApiResponse;
import com.education.feedbacksystem.institution.dto.CollegeResponse;
import com.education.feedbacksystem.institution.dto.CreateCollegeRequest;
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
@RequestMapping("/api/v1/colleges")
@RequiredArgsConstructor
public class CollegeController {

    private final InstitutionService institutionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN')")
    public ApiResponse<CollegeResponse> createCollege(@Valid @RequestBody CreateCollegeRequest request) {
        return ApiResponse.success("College created successfully.", institutionService.createCollege(request));
    }

    @GetMapping
    public ApiResponse<List<CollegeResponse>> getColleges() {
        return ApiResponse.success("Colleges fetched successfully.", institutionService.getColleges());
    }

    @GetMapping("/{collegeId}")
    public ApiResponse<CollegeResponse> getCollege(@PathVariable UUID collegeId) {
        return ApiResponse.success("College fetched successfully.", institutionService.getCollege(collegeId));
    }
}
