package com.education.feedbacksystem.report.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ComplaintOverviewResponse {

    private long totalComplaints;
    private long submittedCount;
    private long underReviewCount;
    private long evidenceRequestedCount;
    private long verifiedCount;
    private long rejectedCount;
    private long actionTakenCount;
    private long closedCount;
}
