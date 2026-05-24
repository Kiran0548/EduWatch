package com.education.feedbacksystem.review.entity;

import com.education.feedbacksystem.common.entity.BaseEntity;
import com.education.feedbacksystem.common.enums.ActionType;
import com.education.feedbacksystem.common.enums.InspectionDecision;
import com.education.feedbacksystem.complaint.entity.Complaint;
import com.education.feedbacksystem.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "inspection_reports")
public class InspectionReport extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "complaint_id", nullable = false)
    private Complaint complaint;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reviewer_id", nullable = false)
    private User reviewer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private InspectionDecision decision;

    @Enumerated(EnumType.STRING)
    @Column(name = "recommended_action", length = 50)
    private ActionType recommendedAction;

    @Column(name = "finding_summary", nullable = false, columnDefinition = "TEXT")
    private String findingSummary;

    @Column(name = "internal_notes", columnDefinition = "TEXT")
    private String internalNotes;

    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt;
}
