package com.education.feedbacksystem.classmanagement.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalTime;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateClassScheduleRequest {

    @NotNull(message = "Subject id is required.")
    private UUID subjectId;

    @NotNull(message = "Teacher id is required.")
    private UUID teacherId;

    @NotNull(message = "College id is required.")
    private UUID collegeId;

    @NotNull(message = "Classroom id is required.")
    private UUID classroomId;

    @NotBlank(message = "Section is required.")
    @Size(max = 50, message = "Section must be at most 50 characters.")
    private String section;

    @Size(max = 50, message = "Room number must be at most 50 characters.")
    private String roomNumber;

    @NotNull(message = "Scheduled day is required.")
    @Min(value = 1, message = "Scheduled day must be between 1 and 7.")
    @Max(value = 7, message = "Scheduled day must be between 1 and 7.")
    private Integer scheduledDay;

    @NotNull(message = "Start time is required.")
    private LocalTime startTime;

    @NotNull(message = "End time is required.")
    private LocalTime endTime;
}
