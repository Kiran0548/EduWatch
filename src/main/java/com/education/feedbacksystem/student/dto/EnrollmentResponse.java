package com.education.feedbacksystem.student.dto;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EnrollmentResponse {

    private UUID id;
    private UUID studentId;
    private String studentName;
    private UUID subjectId;
    private String subjectName;
    private String subjectCode;
    private LocalDateTime createdAt;
}
