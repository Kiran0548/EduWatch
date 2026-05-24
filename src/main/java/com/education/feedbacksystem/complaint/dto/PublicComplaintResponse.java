package com.education.feedbacksystem.complaint.dto;

import com.education.feedbacksystem.common.enums.ComplaintCategory;
import com.education.feedbacksystem.common.enums.ComplaintStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PublicComplaintResponse {

    private UUID id;
    private UUID teacherId;
    private String teacherName;
    private UUID subjectId;
    private String subjectName;
    private UUID classScheduleId;
    private UUID collegeId;
    private String collegeName;
    private UUID districtId;
    private String districtName;
    private UUID departmentId;
    private String departmentName;
    private String section;
    private ComplaintCategory category;
    private String complaintText;
    private Boolean anonymousFlag;
    private LocalDate incidentDate;
    private LocalTime incidentTime;
    private ComplaintStatus status;
    private LocalDateTime createdAt;
}
