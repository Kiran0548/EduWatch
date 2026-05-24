package com.education.feedbacksystem.student.dto;

import jakarta.validation.constraints.Email;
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
public class CreateStudentRequest {

    @NotBlank(message = "Full name is required.")
    @Size(max = 200, message = "Full name must be at most 200 characters.")
    private String fullName;

    @Email(message = "Email must be valid.")
    @NotBlank(message = "Email is required.")
    @Size(max = 200, message = "Email must be at most 200 characters.")
    private String email;

    @NotBlank(message = "Password is required.")
    @Size(min = 8, message = "Password must be at least 8 characters.")
    private String password;

    @NotNull(message = "College id is required.")
    private UUID collegeId;

    @NotNull(message = "Department id is required.")
    private UUID departmentId;

    @NotBlank(message = "Roll number is required.")
    @Size(max = 50, message = "Roll number must be at most 50 characters.")
    private String rollNumber;

    @NotBlank(message = "Appaar id is required.")
    @Size(max = 100, message = "Appaar id must be at most 100 characters.")
    private String appaarId;

    @NotNull(message = "Semester is required.")
    @Min(value = 1, message = "Semester must be at least 1.")
    @Max(value = 12, message = "Semester must be at most 12.")
    private Integer semester;

    @NotBlank(message = "Section is required.")
    @Size(max = 50, message = "Section must be at most 50 characters.")
    private String section;
}
