package com.education.feedbacksystem.complaint.dto;

import com.education.feedbacksystem.common.enums.ComplaintCategory;
import com.education.feedbacksystem.common.enums.ComplaintStatus;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ComplaintFilterRequest {

    private ComplaintStatus status;
    private ComplaintCategory category;
    private UUID teacherId;
    private UUID subjectId;
    private UUID collegeId;
    private LocalDate incidentDateFrom;
    private LocalDate incidentDateTo;
    private int page = 0;
    private int size = 10;
}
