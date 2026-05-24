package com.education.feedbacksystem.student.dto;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class StudentResponse {

    private UUID id;
    private UUID userId;
    private String fullName;
    private String email;
    private String rollNumber;
    private String appaarId;
    private Integer semester;
    private String section;
    private UUID collegeId;
    private String collegeName;
    private UUID departmentId;
    private String departmentName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
