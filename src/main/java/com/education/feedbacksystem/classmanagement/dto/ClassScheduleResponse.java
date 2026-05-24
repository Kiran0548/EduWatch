package com.education.feedbacksystem.classmanagement.dto;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ClassScheduleResponse {

    private UUID id;
    private UUID subjectId;
    private String subjectName;
    private String subjectCode;
    private UUID teacherId;
    private String teacherName;
    private UUID collegeId;
    private String collegeName;
    private UUID departmentId;
    private String departmentName;
    private UUID classroomId;
    private String classroomDisplayName;
    private String section;
    private String roomNumber;
    private Integer scheduledDay;
    private LocalTime startTime;
    private LocalTime endTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
