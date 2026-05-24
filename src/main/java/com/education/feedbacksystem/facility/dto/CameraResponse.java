package com.education.feedbacksystem.facility.dto;

import com.education.feedbacksystem.common.enums.CameraStatus;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CameraResponse {

    private UUID id;
    private UUID classroomId;
    private String classroomDisplayName;
    private UUID collegeId;
    private String collegeName;
    private String cameraCode;
    private String vendorName;
    private String streamReference;
    private CameraStatus status;
    private Integer retentionDays;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
