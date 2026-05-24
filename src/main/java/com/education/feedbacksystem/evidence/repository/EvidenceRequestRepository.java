package com.education.feedbacksystem.evidence.repository;

import com.education.feedbacksystem.evidence.entity.EvidenceRequest;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EvidenceRequestRepository extends JpaRepository<EvidenceRequest, UUID> {

    List<EvidenceRequest> findAllByOrderByCreatedAtDesc();

    List<EvidenceRequest> findByComplaintIdOrderByCreatedAtDesc(UUID complaintId);

    List<EvidenceRequest> findByComplaintId(UUID complaintId);

    void deleteByComplaintId(UUID complaintId);
}
