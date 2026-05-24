package com.education.feedbacksystem.institution.controller;

import com.education.feedbacksystem.common.dto.ApiResponse;
import com.education.feedbacksystem.institution.dto.CreateUniversityRequest;
import com.education.feedbacksystem.institution.dto.UniversityResponse;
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
@RequestMapping("/api/v1/universities")
@RequiredArgsConstructor
public class UniversityController {

    private final InstitutionService institutionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN')")
    public ApiResponse<UniversityResponse> createUniversity(@Valid @RequestBody CreateUniversityRequest request) {
        return ApiResponse.success("University created successfully.", institutionService.createUniversity(request));
    }

    @GetMapping
    public ApiResponse<List<UniversityResponse>> getUniversities() {
        return ApiResponse.success("Universities fetched successfully.", institutionService.getUniversities());
    }

    @GetMapping("/{universityId}")
    public ApiResponse<UniversityResponse> getUniversity(@PathVariable UUID universityId) {
        return ApiResponse.success("University fetched successfully.", institutionService.getUniversity(universityId));
    }
}
