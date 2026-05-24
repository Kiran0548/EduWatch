package com.education.feedbacksystem.complaint.dto;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ComplaintAttachmentResponse {

    private UUID id;
    private UUID complaintId;
    private String fileName;
    private String fileUrl;
    private LocalDateTime uploadedAt;
}
