package com.education.feedbacksystem.subject.repository;

import com.education.feedbacksystem.subject.entity.Subject;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubjectRepository extends JpaRepository<Subject, UUID> {

    Optional<Subject> findByCode(String code);
}
