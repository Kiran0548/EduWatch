package com.education.feedbacksystem.student.entity;

import com.education.feedbacksystem.common.entity.BaseEntity;
import com.education.feedbacksystem.subject.entity.Subject;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "student_enrollments",
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_student_subject_enrollment", columnNames = {"student_id", "subject_id"})
        }
)
public class StudentEnrollment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;
}
