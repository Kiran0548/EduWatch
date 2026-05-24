package com.education.feedbacksystem.facility.entity;

import com.education.feedbacksystem.common.entity.BaseEntity;
import com.education.feedbacksystem.common.enums.CameraStatus;
import com.education.feedbacksystem.evidence.entity.EvidenceRequest;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "cameras")
public class Camera extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "classroom_id", nullable = false)
    private Classroom classroom;

    @Column(name = "camera_code", nullable = false, unique = true, length = 100)
    private String cameraCode;

    @Column(name = "vendor_name", length = 100)
    private String vendorName;

    @Column(name = "stream_reference", nullable = false, length = 500)
    private String streamReference;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CameraStatus status = CameraStatus.ACTIVE;

    @Column(name = "retention_days", nullable = false)
    private Integer retentionDays;

    @OneToMany(mappedBy = "camera", cascade = CascadeType.ALL, orphanRemoval = false)
    private Set<EvidenceRequest> evidenceRequests = new LinkedHashSet<>();
}
