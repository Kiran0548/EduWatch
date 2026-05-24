package com.education.feedbacksystem.report.controller;

import com.education.feedbacksystem.common.dto.ApiResponse;
import com.education.feedbacksystem.report.dto.CollegeComplaintReportResponse;
import com.education.feedbacksystem.report.dto.ComplaintOverviewResponse;
import com.education.feedbacksystem.report.dto.TeacherComplaintReportResponse;
import com.education.feedbacksystem.report.service.ReportService;
import com.education.feedbacksystem.security.CustomUserDetails;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR')")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/complaints/overview")
    public ApiResponse<ComplaintOverviewResponse> getComplaintOverview(
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ApiResponse.success(
                "Complaint overview fetched successfully.",
                reportService.getComplaintOverview(currentUser)
        );
    }

    @GetMapping("/teachers/{teacherId}/complaints")
    public ApiResponse<TeacherComplaintReportResponse> getTeacherComplaintReport(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID teacherId
    ) {
        return ApiResponse.success(
                "Teacher complaint report fetched successfully.",
                reportService.getTeacherComplaintReport(currentUser, teacherId)
        );
    }

    @GetMapping("/colleges/{collegeId}/complaints")
    public ApiResponse<CollegeComplaintReportResponse> getCollegeComplaintReport(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable UUID collegeId
    ) {
        return ApiResponse.success(
                "College complaint report fetched successfully.",
                reportService.getCollegeComplaintReport(currentUser, collegeId)
        );
    }
}
