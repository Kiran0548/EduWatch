package com.education.feedbacksystem.complaint.dto;

import com.education.feedbacksystem.common.enums.ComplaintStatus;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ComplaintStatusHistoryResponse {

    private UUID id;
    private ComplaintStatus status;
    private String remarks;
    private UUID updatedById;
    private String updatedByName;
    private LocalDateTime updatedAt;
}
