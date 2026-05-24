package com.education.feedbacksystem.institution.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateDistrictRequest {

    @NotNull(message = "State id is required.")
    private UUID stateId;

    @NotBlank(message = "District name is required.")
    @Size(max = 150, message = "District name must be at most 150 characters.")
    private String name;

    @Size(max = 50, message = "District code must be at most 50 characters.")
    private String code;
}
