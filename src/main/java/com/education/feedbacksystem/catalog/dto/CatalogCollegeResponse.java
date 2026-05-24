package com.education.feedbacksystem.catalog.dto;

import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CatalogCollegeResponse {

    private UUID id;
    private String name;
    private String code;
    private String address;
    private UUID universityId;
    private String universityName;
    private UUID stateId;
    private String stateName;
    private UUID districtId;
    private String districtName;
    private long teacherCount;
    private long departmentCount;
}
