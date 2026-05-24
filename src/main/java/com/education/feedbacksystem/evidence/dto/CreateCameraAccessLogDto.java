package com.education.feedbacksystem.evidence.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateCameraAccessLogDto {

    @NotNull(message = "Evidence request id is required.")
    private UUID evidenceRequestId;

    @NotBlank(message = "Purpose is required.")
    private String purpose;
}
