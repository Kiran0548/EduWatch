package com.education.feedbacksystem.complaint.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.education.feedbacksystem.common.enums.ComplaintStatus;
import org.junit.jupiter.api.Test;

class ComplaintWorkflowPolicyTest {

    @Test
    void shouldAllowExpectedProductionTransitions() {
        assertTrue(ComplaintWorkflowPolicy.canTransition(ComplaintStatus.SUBMITTED, ComplaintStatus.UNDER_REVIEW));
        assertTrue(ComplaintWorkflowPolicy.canTransition(ComplaintStatus.UNDER_REVIEW, ComplaintStatus.VERIFIED));
        assertTrue(ComplaintWorkflowPolicy.canTransition(ComplaintStatus.VERIFIED, ComplaintStatus.ACTION_TAKEN));
        assertTrue(ComplaintWorkflowPolicy.canTransition(ComplaintStatus.ACTION_TAKEN, ComplaintStatus.CLOSED));
    }

    @Test
    void shouldRejectInvalidProductionTransitions() {
        assertFalse(ComplaintWorkflowPolicy.canTransition(ComplaintStatus.SUBMITTED, ComplaintStatus.ACTION_TAKEN));
        assertFalse(ComplaintWorkflowPolicy.canTransition(ComplaintStatus.REJECTED, ComplaintStatus.VERIFIED));
        assertFalse(ComplaintWorkflowPolicy.canTransition(ComplaintStatus.CLOSED, ComplaintStatus.UNDER_REVIEW));
    }
}
