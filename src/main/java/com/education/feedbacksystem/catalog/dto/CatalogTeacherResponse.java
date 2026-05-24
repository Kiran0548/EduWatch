package com.education.feedbacksystem.catalog.dto;

import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CatalogTeacherResponse {

    private UUID id;
    private String fullName;
    private String designation;
    private String employeeCode;
    private UUID collegeId;
    private String collegeName;
    private UUID districtId;
    private String districtName;
    private UUID departmentId;
    private String departmentName;
    private long assignmentCount;
}
