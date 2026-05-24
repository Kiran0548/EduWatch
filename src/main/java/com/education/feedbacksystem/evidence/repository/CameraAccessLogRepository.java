package com.education.feedbacksystem.evidence.repository;

import com.education.feedbacksystem.evidence.entity.CameraAccessLog;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CameraAccessLogRepository extends JpaRepository<CameraAccessLog, UUID> {

    List<CameraAccessLog> findByEvidenceRequestIdOrderByCreatedAtDesc(UUID evidenceRequestId);

    void deleteByEvidenceRequestId(UUID evidenceRequestId);
}
