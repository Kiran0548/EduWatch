package com.education.feedbacksystem.teacher.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateTeacherRequest {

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

    @NotBlank(message = "Employee code is required.")
    @Size(max = 50, message = "Employee code must be at most 50 characters.")
    private String employeeCode;

    @Size(max = 150, message = "Designation must be at most 150 characters.")
    private String designation;
}
