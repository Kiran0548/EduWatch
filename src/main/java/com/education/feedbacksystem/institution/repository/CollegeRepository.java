package com.education.feedbacksystem.institution.repository;

import com.education.feedbacksystem.institution.entity.College;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CollegeRepository extends JpaRepository<College, UUID> {

    Optional<College> findByCode(String code);

    List<College> findByDistrictIdOrderByNameAsc(UUID districtId);

    List<College> findByDistrictStateIdOrderByNameAsc(UUID stateId);
}
