package com.education.feedbacksystem.subject.dto;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SubjectResponse {

    private UUID id;
    private String name;
    private String code;
    private Integer semester;
    private UUID departmentId;
    private String departmentName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
