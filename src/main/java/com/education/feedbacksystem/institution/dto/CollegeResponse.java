package com.education.feedbacksystem.institution.dto;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CollegeResponse {

    private UUID id;
    private String name;
    private String code;
    private String address;
    private UUID universityId;
    private String universityName;
    private UUID districtId;
    private String districtName;
    private UUID stateId;
    private String stateName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
