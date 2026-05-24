package com.education.feedbacksystem.institution.controller;

import com.education.feedbacksystem.common.dto.ApiResponse;
import com.education.feedbacksystem.institution.dto.CreateDistrictRequest;
import com.education.feedbacksystem.institution.dto.DistrictResponse;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/districts")
@RequiredArgsConstructor
public class DistrictController {

    private final InstitutionService institutionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN')")
    public ApiResponse<DistrictResponse> createDistrict(@Valid @RequestBody CreateDistrictRequest request) {
        return ApiResponse.success("District created successfully.", institutionService.createDistrict(request));
    }

    @GetMapping
    public ApiResponse<List<DistrictResponse>> getDistricts(@RequestParam(required = false) UUID stateId) {
        return ApiResponse.success("Districts fetched successfully.", institutionService.getDistricts(stateId));
    }

    @GetMapping("/{districtId}")
    public ApiResponse<DistrictResponse> getDistrict(@PathVariable UUID districtId) {
        return ApiResponse.success("District fetched successfully.", institutionService.getDistrict(districtId));
    }
}
