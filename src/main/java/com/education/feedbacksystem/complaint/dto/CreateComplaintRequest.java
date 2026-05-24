package com.education.feedbacksystem.complaint.dto;

import com.education.feedbacksystem.common.enums.ComplaintCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateComplaintRequest {

    @NotNull(message = "Teacher id is required.")
    private UUID teacherId;

    @NotNull(message = "Subject id is required.")
    private UUID subjectId;

    @NotNull(message = "Class schedule id is required.")
    private UUID classScheduleId;

    @NotNull(message = "Complaint category is required.")
    private ComplaintCategory category;

    @NotBlank(message = "Complaint text is required.")
    private String complaintText;

    @NotNull(message = "Incident date is required.")
    private LocalDate incidentDate;

    private LocalTime incidentTime;

    @NotNull(message = "Anonymous flag is required.")
    private Boolean anonymousFlag;
}
