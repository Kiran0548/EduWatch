package com.education.feedbacksystem.institution.dto;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UniversityResponse {

    private UUID id;
    private String name;
    private String code;
    private String address;
    private UUID stateId;
    private String stateName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
