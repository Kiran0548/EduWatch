package com.education.feedbacksystem.institution.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateStateRequest {

    @NotBlank(message = "State name is required.")
    @Size(max = 150, message = "State name must be at most 150 characters.")
    private String name;

    @Size(max = 50, message = "State code must be at most 50 characters.")
    private String code;
}
