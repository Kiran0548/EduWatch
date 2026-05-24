package com.education.feedbacksystem.institution.repository;

import com.education.feedbacksystem.institution.entity.Department;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, UUID> {

    boolean existsByCollegeIdAndNameIgnoreCase(UUID collegeId, String name);

    Optional<Department> findByCollegeIdAndNameIgnoreCase(UUID collegeId, String name);
}
