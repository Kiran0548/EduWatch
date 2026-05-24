package com.education.feedbacksystem.institution.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateUniversityRequest {

    @NotNull(message = "State id is required.")
    private UUID stateId;

    @NotBlank(message = "University name is required.")
    @Size(max = 200, message = "University name must be at most 200 characters.")
    private String name;

    @NotBlank(message = "University code is required.")
    @Size(max = 50, message = "University code must be at most 50 characters.")
    private String code;

    @Size(max = 500, message = "Address must be at most 500 characters.")
    private String address;
}
