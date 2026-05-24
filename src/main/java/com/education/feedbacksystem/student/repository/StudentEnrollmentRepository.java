package com.education.feedbacksystem.student.repository;

import com.education.feedbacksystem.student.entity.StudentEnrollment;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentEnrollmentRepository extends JpaRepository<StudentEnrollment, UUID> {

    boolean existsByStudentIdAndSubjectId(UUID studentId, UUID subjectId);

    List<StudentEnrollment> findByStudentId(UUID studentId);

    void deleteByStudentId(UUID studentId);
}
