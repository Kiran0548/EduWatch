package com.education.feedbacksystem.marksheet.repository;

import com.education.feedbacksystem.marksheet.entity.StudentMarksheet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentMarksheetRepository extends JpaRepository<StudentMarksheet, UUID> {

    List<StudentMarksheet> findByStudentId(UUID studentId);

    Optional<StudentMarksheet> findByStudentIdAndSubjectId(UUID studentId, UUID subjectId);

    void deleteByStudentId(UUID studentId);
}
