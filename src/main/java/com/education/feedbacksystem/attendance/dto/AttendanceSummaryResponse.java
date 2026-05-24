package com.education.feedbacksystem.attendance.dto;

import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AttendanceSummaryResponse {

    private UUID studentId;
    private String studentName;
    private long totalClasses;
    private long presentClasses;
    private long absentClasses;
    private long leaveClasses;
    private double attendancePercentage;
}
