package com.education.feedbacksystem.report.dto;

import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CollegeComplaintReportResponse {

    private UUID collegeId;
    private String collegeName;
    private String universityName;
    private long totalComplaints;
    private long submittedCount;
    private long underReviewCount;
    private long evidenceRequestedCount;
    private long verifiedCount;
    private long rejectedCount;
    private long actionTakenCount;
    private long closedCount;
}
