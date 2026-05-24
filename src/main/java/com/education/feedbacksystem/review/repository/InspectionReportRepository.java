package com.education.feedbacksystem.review.repository;

import com.education.feedbacksystem.review.entity.InspectionReport;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InspectionReportRepository extends JpaRepository<InspectionReport, UUID> {

    List<InspectionReport> findByComplaintIdOrderBySubmittedAtDesc(UUID complaintId);

    void deleteByComplaintId(UUID complaintId);
}
