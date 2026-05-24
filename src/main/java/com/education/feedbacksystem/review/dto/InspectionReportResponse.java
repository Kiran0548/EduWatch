package com.education.feedbacksystem.review.dto;

import com.education.feedbacksystem.common.enums.ActionType;
import com.education.feedbacksystem.common.enums.InspectionDecision;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class InspectionReportResponse {

    private UUID id;
    private UUID complaintId;
    private UUID reviewerId;
    private String reviewerName;
    private InspectionDecision decision;
    private ActionType recommendedAction;
    private String findingSummary;
    private String internalNotes;
    private LocalDateTime submittedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
