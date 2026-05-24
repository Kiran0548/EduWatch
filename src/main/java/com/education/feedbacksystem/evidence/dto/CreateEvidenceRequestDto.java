package com.education.feedbacksystem.evidence.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateEvidenceRequestDto {

    @NotNull(message = "Complaint id is required.")
    private UUID complaintId;

    @NotNull(message = "Camera id is required.")
    private UUID cameraId;

    @NotNull(message = "Requested start time is required.")
    private LocalDateTime requestedStartTime;

    @NotNull(message = "Requested end time is required.")
    private LocalDateTime requestedEndTime;
}
