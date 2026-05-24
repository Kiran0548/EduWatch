package com.education.feedbacksystem.institution.repository;

import com.education.feedbacksystem.institution.entity.District;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DistrictRepository extends JpaRepository<District, UUID> {

    Optional<District> findByStateIdAndNameIgnoreCase(UUID stateId, String name);

    List<District> findByStateIdOrderByNameAsc(UUID stateId);
}
