package com.education.feedbacksystem.institution.dto;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DistrictResponse {

    private UUID id;
    private UUID stateId;
    private String stateName;
    private String name;
    private String code;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
