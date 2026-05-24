package com.education.feedbacksystem.student.repository;

import com.education.feedbacksystem.student.entity.Student;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, UUID> {

    Optional<Student> findByRollNumber(String rollNumber);

    Optional<Student> findByAppaarId(String appaarId);

    Optional<Student> findByUserId(UUID userId);
}
