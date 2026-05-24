package com.education.feedbacksystem.complaint.repository;

import com.education.feedbacksystem.complaint.entity.ComplaintStatusHistory;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintStatusHistoryRepository extends JpaRepository<ComplaintStatusHistory, UUID> {

    java.util.List<ComplaintStatusHistory> findByComplaintId(UUID complaintId);

    void deleteByComplaintId(UUID complaintId);
}
