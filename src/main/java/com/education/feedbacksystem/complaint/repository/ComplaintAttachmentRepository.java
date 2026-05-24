package com.education.feedbacksystem.complaint.repository;

import com.education.feedbacksystem.complaint.entity.ComplaintAttachment;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintAttachmentRepository extends JpaRepository<ComplaintAttachment, UUID> {

    List<ComplaintAttachment> findByComplaintIdOrderByCreatedAtDesc(UUID complaintId);

    List<ComplaintAttachment> findByComplaintId(UUID complaintId);

    void deleteByComplaintId(UUID complaintId);
}
