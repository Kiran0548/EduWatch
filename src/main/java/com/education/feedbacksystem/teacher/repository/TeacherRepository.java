package com.education.feedbacksystem.teacher.repository;

import com.education.feedbacksystem.teacher.entity.Teacher;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeacherRepository extends JpaRepository<Teacher, UUID> {

    Optional<Teacher> findByEmployeeCode(String employeeCode);

    Optional<Teacher> findByUserId(UUID userId);
}
