package com.education.feedbacksystem.institution.repository;

import com.education.feedbacksystem.institution.entity.University;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UniversityRepository extends JpaRepository<University, UUID> {

    Optional<University> findByCode(String code);
}
