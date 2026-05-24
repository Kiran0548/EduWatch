package com.education.feedbacksystem.evidence.dto;

import com.education.feedbacksystem.common.enums.EvidenceApprovalStatus;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EvidenceRequestResponse {

    private UUID id;
    private UUID complaintId;
    private UUID requestedById;
    private String requestedByName;
    private UUID cameraId;
    private String cameraCode;
    private UUID classroomId;
    private String classroomDisplayName;
    private LocalDateTime requestedStartTime;
    private LocalDateTime requestedEndTime;
    private EvidenceApprovalStatus approvalStatus;
    private String reviewNotes;
    private LocalDateTime reviewedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<CameraAccessLogResponse> accessLogs;
}
