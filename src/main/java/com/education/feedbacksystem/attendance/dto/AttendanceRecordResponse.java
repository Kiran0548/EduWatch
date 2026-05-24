package com.education.feedbacksystem.attendance.dto;

import com.education.feedbacksystem.common.enums.AttendanceStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AttendanceRecordResponse {

    private UUID id;
    private UUID classScheduleId;
    private UUID studentId;
    private String studentName;
    private LocalDate classDate;
    private AttendanceStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
