package com.education.feedbacksystem.teacher.dto;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TeacherResponse {

    private UUID id;
    private UUID userId;
    private String fullName;
    private String email;
    private String employeeCode;
    private String designation;
    private UUID collegeId;
    private String collegeName;
    private UUID departmentId;
    private String departmentName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
