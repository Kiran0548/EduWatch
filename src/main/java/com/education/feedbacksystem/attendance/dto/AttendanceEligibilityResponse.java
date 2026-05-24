package com.education.feedbacksystem.attendance.dto;

import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AttendanceEligibilityResponse {

    private UUID studentId;
    private UUID teacherId;
    private UUID subjectId;
    private long totalClasses;
    private long attendedClasses;
    private double attendancePercentage;
    private boolean eligible;
    private double requiredPercentage;
}
