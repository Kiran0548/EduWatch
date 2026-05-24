package com.education.feedbacksystem.action.dto;

import com.education.feedbacksystem.common.enums.ActionType;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ActionTakenResponse {

    private UUID id;
    private UUID complaintId;
    private ActionType actionType;
    private String description;
    private UUID approvedById;
    private String approvedByName;
    private LocalDateTime actionDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
