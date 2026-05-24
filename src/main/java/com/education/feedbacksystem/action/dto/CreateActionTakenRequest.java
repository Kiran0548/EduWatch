package com.education.feedbacksystem.action.dto;

import com.education.feedbacksystem.common.enums.ActionType;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateActionTakenRequest {

    @NotNull(message = "Complaint id is required.")
    private UUID complaintId;

    @NotNull(message = "Action type is required.")
    private ActionType actionType;

    private String description;
}
