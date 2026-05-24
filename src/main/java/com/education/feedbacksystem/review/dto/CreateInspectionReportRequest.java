package com.education.feedbacksystem.review.dto;

import com.education.feedbacksystem.common.enums.ActionType;
import com.education.feedbacksystem.common.enums.InspectionDecision;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateInspectionReportRequest {

    @NotNull(message = "Complaint id is required.")
    private UUID complaintId;

    @NotNull(message = "Inspection decision is required.")
    private InspectionDecision decision;

    private ActionType recommendedAction;

    @NotBlank(message = "Finding summary is required.")
    private String findingSummary;

    private String internalNotes;
}
