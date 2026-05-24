package com.education.feedbacksystem.attendance.controller;

import com.education.feedbacksystem.attendance.dto.AttendanceEligibilityResponse;
import com.education.feedbacksystem.attendance.dto.AttendanceRecordResponse;
import com.education.feedbacksystem.attendance.dto.AttendanceSummaryResponse;
import com.education.feedbacksystem.attendance.dto.AttendanceUploadResponse;
import com.education.feedbacksystem.attendance.dto.MarkAttendanceRequest;
import com.education.feedbacksystem.attendance.service.AttendanceService;
import com.education.feedbacksystem.common.dto.ApiResponse;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/mark")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN')")
    public ApiResponse<AttendanceRecordResponse> markAttendance(@Valid @RequestBody MarkAttendanceRequest request) {
        return ApiResponse.success("Attendance marked successfully.", attendanceService.markAttendance(request));
    }

    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN')")
    public ApiResponse<AttendanceUploadResponse> uploadAttendanceCsv(@RequestParam("file") MultipartFile file) {
        return ApiResponse.success(
                "Attendance CSV processed successfully.",
                attendanceService.uploadAttendanceCsv(file)
        );
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR', 'STUDENT')")
    public ApiResponse<AttendanceSummaryResponse> getStudentSummary(@RequestParam UUID studentId) {
        return ApiResponse.success("Attendance summary fetched successfully.", attendanceService.getStudentSummary(studentId));
    }

    @GetMapping("/eligibility")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN', 'STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR', 'STUDENT')")
    public ApiResponse<AttendanceEligibilityResponse> getEligibility(
            @RequestParam UUID studentId,
            @RequestParam UUID teacherId,
            @RequestParam UUID subjectId
    ) {
        return ApiResponse.success(
                "Attendance eligibility fetched successfully.",
                attendanceService.getAttendanceEligibility(studentId, teacherId, subjectId)
        );
    }
}
