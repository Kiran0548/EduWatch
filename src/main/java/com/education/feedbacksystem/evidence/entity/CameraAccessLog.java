package com.education.feedbacksystem.evidence.entity;

import com.education.feedbacksystem.common.entity.BaseEntity;
import com.education.feedbacksystem.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "camera_access_logs")
public class CameraAccessLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evidence_request_id", nullable = false)
    private EvidenceRequest evidenceRequest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "accessed_by_id", nullable = false)
    private User accessedBy;

    @Column(nullable = false, length = 255)
    private String purpose;
}
