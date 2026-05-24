package com.education.feedbacksystem.facility.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateClassroomRequest {

    @NotNull(message = "College id is required.")
    private UUID collegeId;

    @NotBlank(message = "Building name is required.")
    @Size(max = 150, message = "Building name must be at most 150 characters.")
    private String buildingName;

    @Size(max = 50, message = "Floor must be at most 50 characters.")
    private String floor;

    @NotBlank(message = "Room number is required.")
    @Size(max = 50, message = "Room number must be at most 50 characters.")
    private String roomNumber;

    @NotBlank(message = "Display name is required.")
    @Size(max = 200, message = "Display name must be at most 200 characters.")
    private String displayName;
}
