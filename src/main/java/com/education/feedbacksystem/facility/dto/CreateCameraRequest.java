package com.education.feedbacksystem.facility.dto;

import com.education.feedbacksystem.common.enums.CameraStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateCameraRequest {

    @NotNull(message = "Classroom id is required.")
    private UUID classroomId;

    @NotBlank(message = "Camera code is required.")
    @Size(max = 100, message = "Camera code must be at most 100 characters.")
    private String cameraCode;

    @Size(max = 100, message = "Vendor name must be at most 100 characters.")
    private String vendorName;

    @NotBlank(message = "Stream reference is required.")
    @Size(max = 500, message = "Stream reference must be at most 500 characters.")
    private String streamReference;

    @NotNull(message = "Camera status is required.")
    private CameraStatus status;

    @NotNull(message = "Retention days is required.")
    @Min(value = 1, message = "Retention days must be at least 1.")
    private Integer retentionDays;
}
