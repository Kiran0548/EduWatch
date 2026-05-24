package com.education.feedbacksystem.institution.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateDepartmentRequest {

    @NotNull(message = "College id is required.")
    private UUID collegeId;

    @NotBlank(message = "Department name is required.")
    @Size(max = 150, message = "Department name must be at most 150 characters.")
    private String name;

    @Size(max = 50, message = "Department code must be at most 50 characters.")
    private String code;
}
