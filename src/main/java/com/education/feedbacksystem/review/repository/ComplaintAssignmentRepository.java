package com.education.feedbacksystem.review.repository;

import com.education.feedbacksystem.review.entity.ComplaintAssignment;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.education.feedbacksystem.common.enums.ComplaintAssignmentStatus;

public interface ComplaintAssignmentRepository extends JpaRepository<ComplaintAssignment, UUID> {

    List<ComplaintAssignment> findByComplaintIdOrderByAssignedAtDesc(UUID complaintId);

    List<ComplaintAssignment> findByAssignedToIdOrderByAssignedAtDesc(UUID assignedToId);

    Page<ComplaintAssignment> findByAssignedToId(UUID assignedToId, Pageable pageable);

    Page<ComplaintAssignment> findByAssignedToIdAndStatus(UUID assignedToId, ComplaintAssignmentStatus status, Pageable pageable);

    void deleteByComplaintId(UUID complaintId);
}
