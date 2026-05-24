package com.education.feedbacksystem.action.repository;

import com.education.feedbacksystem.action.entity.ActionTaken;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActionTakenRepository extends JpaRepository<ActionTaken, UUID> {

    List<ActionTaken> findByComplaintIdOrderByActionDateDesc(UUID complaintId);

    void deleteByComplaintId(UUID complaintId);
}
