package com.education.feedbacksystem.complaint.service;

import com.education.feedbacksystem.common.enums.ComplaintStatus;
import java.util.EnumSet;
import java.util.Map;

public final class ComplaintWorkflowPolicy {

    private static final Map<ComplaintStatus, EnumSet<ComplaintStatus>> ALLOWED_TRANSITIONS = Map.of(
            ComplaintStatus.SUBMITTED, EnumSet.of(
                    ComplaintStatus.UNDER_REVIEW,
                    ComplaintStatus.EVIDENCE_REQUESTED,
                    ComplaintStatus.REJECTED,
                    ComplaintStatus.CLOSED
            ),
            ComplaintStatus.UNDER_REVIEW, EnumSet.of(
                    ComplaintStatus.EVIDENCE_REQUESTED,
                    ComplaintStatus.VERIFIED,
                    ComplaintStatus.REJECTED,
                    ComplaintStatus.CLOSED
            ),
            ComplaintStatus.EVIDENCE_REQUESTED, EnumSet.of(
                    ComplaintStatus.UNDER_REVIEW,
                    ComplaintStatus.VERIFIED,
                    ComplaintStatus.REJECTED
            ),
            ComplaintStatus.VERIFIED, EnumSet.of(
                    ComplaintStatus.ACTION_TAKEN,
                    ComplaintStatus.CLOSED
            ),
            ComplaintStatus.REJECTED, EnumSet.of(ComplaintStatus.CLOSED),
            ComplaintStatus.ACTION_TAKEN, EnumSet.of(ComplaintStatus.CLOSED),
            ComplaintStatus.CLOSED, EnumSet.noneOf(ComplaintStatus.class)
    );

    private ComplaintWorkflowPolicy() {
    }

    public static boolean canTransition(ComplaintStatus currentStatus, ComplaintStatus nextStatus) {
        if (currentStatus == null || nextStatus == null) {
            return false;
        }
        if (currentStatus == nextStatus) {
            return true;
        }
        return ALLOWED_TRANSITIONS.getOrDefault(currentStatus, EnumSet.noneOf(ComplaintStatus.class)).contains(nextStatus);
    }
}
