package com.education.feedbacksystem.subject.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateSubjectRequest {

    @NotNull(message = "Department id is required.")
    private UUID departmentId;

    @NotBlank(message = "Subject name is required.")
    @Size(max = 200, message = "Subject name must be at most 200 characters.")
    private String name;

    @NotBlank(message = "Subject code is required.")
    @Size(max = 50, message = "Subject code must be at most 50 characters.")
    private String code;

    @NotNull(message = "Semester is required.")
    @Min(value = 1, message = "Semester must be at least 1.")
    @Max(value = 12, message = "Semester must be at most 12.")
    private Integer semester;
}
