package com.education.feedbacksystem.review.dto;

import com.education.feedbacksystem.common.enums.ComplaintAssignmentStatus;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ComplaintAssignmentResponse {

    private UUID id;
    private UUID complaintId;
    private UUID assignedById;
    private String assignedByName;
    private UUID assignedToId;
    private String assignedToName;
    private ComplaintAssignmentStatus status;
    private String notes;
    private LocalDateTime assignedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
