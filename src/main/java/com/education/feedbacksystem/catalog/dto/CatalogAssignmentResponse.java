package com.education.feedbacksystem.catalog.dto;

import java.time.LocalTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CatalogAssignmentResponse {

    private UUID classScheduleId;
    private UUID teacherId;
    private String teacherName;
    private UUID collegeId;
    private String collegeName;
    private UUID districtId;
    private String districtName;
    private UUID departmentId;
    private String departmentName;
    private UUID subjectId;
    private String subjectName;
    private String subjectCode;
    private Integer semester;
    private String section;
    private Integer scheduledDay;
    private LocalTime startTime;
    private LocalTime endTime;
    private UUID classroomId;
    private String classroomDisplayName;
}
