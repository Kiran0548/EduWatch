package com.education.feedbacksystem.complaint.repository;

import com.education.feedbacksystem.common.enums.ComplaintStatus;
import com.education.feedbacksystem.complaint.entity.Complaint;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ComplaintRepository extends JpaRepository<Complaint, UUID>, JpaSpecificationExecutor<Complaint> {

    List<Complaint> findByStudentIdOrderByCreatedAtDesc(UUID studentId);

    List<Complaint> findByStudentId(UUID studentId);

    List<Complaint> findAllByOrderByCreatedAtDesc();

    long countByStatus(ComplaintStatus status);

    void deleteByStudentId(UUID studentId);
}
