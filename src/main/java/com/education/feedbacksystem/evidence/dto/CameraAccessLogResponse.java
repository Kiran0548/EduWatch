package com.education.feedbacksystem.evidence.dto;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CameraAccessLogResponse {

    private UUID id;
    private UUID evidenceRequestId;
    private UUID cameraId;
    private String cameraCode;
    private UUID accessedById;
    private String accessedByName;
    private String purpose;
    private LocalDateTime createdAt;
}
