package com.education.feedbacksystem.institution.repository;

import com.education.feedbacksystem.institution.entity.State;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StateRepository extends JpaRepository<State, UUID> {

    Optional<State> findByNameIgnoreCase(String name);
}
