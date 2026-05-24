package com.education.feedbacksystem.review.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateComplaintAssignmentRequest {

    @NotNull(message = "Complaint id is required.")
    private UUID complaintId;

    @NotNull(message = "Assigned to user id is required.")
    private UUID assignedToUserId;

    @NotBlank(message = "Assignment notes are required.")
    private String notes;
}
