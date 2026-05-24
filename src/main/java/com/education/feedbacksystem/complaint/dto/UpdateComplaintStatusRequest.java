package com.education.feedbacksystem.complaint.dto;

import com.education.feedbacksystem.common.enums.ComplaintStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateComplaintStatusRequest {

    @NotNull(message = "Complaint status is required.")
    private ComplaintStatus status;

    private String remarks;
}
