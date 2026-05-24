package com.education.feedbacksystem.evidence.dto;

import com.education.feedbacksystem.common.enums.EvidenceApprovalStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateEvidenceRequestDto {

    @NotNull(message = "Approval status is required.")
    private EvidenceApprovalStatus approvalStatus;

    private String reviewNotes;
}
