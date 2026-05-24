package com.education.feedbacksystem.attendance.dto;

import com.education.feedbacksystem.common.enums.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MarkAttendanceRequest {

    @NotNull(message = "Class schedule id is required.")
    private UUID classScheduleId;

    @NotNull(message = "Student id is required.")
    private UUID studentId;

    @NotNull(message = "Class date is required.")
    private LocalDate classDate;

    @NotNull(message = "Attendance status is required.")
    private AttendanceStatus status;
}
