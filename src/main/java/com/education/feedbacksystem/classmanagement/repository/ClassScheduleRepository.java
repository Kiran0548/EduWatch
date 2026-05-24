package com.education.feedbacksystem.classmanagement.repository;

import com.education.feedbacksystem.classmanagement.entity.ClassSchedule;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClassScheduleRepository extends JpaRepository<ClassSchedule, UUID> {
}
