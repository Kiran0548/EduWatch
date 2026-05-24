package com.education.feedbacksystem.report.dto;

import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TeacherComplaintReportResponse {

    private UUID teacherId;
    private String teacherName;
    private String employeeCode;
    private String collegeName;
    private String departmentName;
    private long totalComplaints;
    private long submittedCount;
    private long underReviewCount;
    private long verifiedCount;
    private long rejectedCount;
    private long actionTakenCount;
    private long closedCount;
}
