package com.education.feedbacksystem.catalog.controller;

import com.education.feedbacksystem.catalog.dto.CatalogAssignmentResponse;
import com.education.feedbacksystem.catalog.dto.CatalogCollegeResponse;
import com.education.feedbacksystem.catalog.dto.CatalogTeacherResponse;
import com.education.feedbacksystem.catalog.service.CatalogService;
import com.education.feedbacksystem.common.dto.ApiResponse;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/catalog")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class CatalogController {

    private final CatalogService catalogService;

    @GetMapping("/colleges")
    public ApiResponse<List<CatalogCollegeResponse>> getColleges(
            @RequestParam(required = false) UUID stateId,
            @RequestParam(required = false) UUID districtId
    ) {
        return ApiResponse.success("Catalog colleges fetched successfully.", catalogService.getColleges(stateId, districtId));
    }

    @GetMapping("/colleges/{collegeId}/teachers")
    public ApiResponse<List<CatalogTeacherResponse>> getCollegeTeachers(@PathVariable UUID collegeId) {
        return ApiResponse.success("Catalog teachers fetched successfully.", catalogService.getCollegeTeachers(collegeId));
    }

    @GetMapping("/teachers/{teacherId}/assignments")
    public ApiResponse<List<CatalogAssignmentResponse>> getTeacherAssignments(@PathVariable UUID teacherId) {
        return ApiResponse.success("Teacher assignments fetched successfully.", catalogService.getTeacherAssignments(teacherId));
    }
}
