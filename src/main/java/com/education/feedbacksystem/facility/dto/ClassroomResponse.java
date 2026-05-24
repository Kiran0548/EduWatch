package com.education.feedbacksystem.facility.dto;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ClassroomResponse {

    private UUID id;
    private UUID collegeId;
    private String collegeName;
    private String buildingName;
    private String floor;
    private String roomNumber;
    private String displayName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
