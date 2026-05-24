package com.education.feedbacksystem.institution.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateCollegeRequest {

    @NotNull(message = "University id is required.")
    private UUID universityId;

    @NotNull(message = "District id is required.")
    private UUID districtId;

    @NotBlank(message = "College name is required.")
    @Size(max = 200, message = "College name must be at most 200 characters.")
    private String name;

    @NotBlank(message = "College code is required.")
    @Size(max = 50, message = "College code must be at most 50 characters.")
    private String code;

    @Size(max = 500, message = "Address must be at most 500 characters.")
    private String address;
}
