package com.education.feedbacksystem.marksheet.entity;

import com.education.feedbacksystem.common.entity.BaseEntity;
import com.education.feedbacksystem.student.entity.Student;
import com.education.feedbacksystem.subject.entity.Subject;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "student_marksheets",
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_student_marksheets_student_subject", columnNames = {"student_id", "subject_id"})
        }
)
public class StudentMarksheet extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @Column(nullable = false)
    private Integer semester;

    @Column(name = "internal_marks", nullable = false, precision = 5, scale = 2)
    private BigDecimal internalMarks;

    @Column(name = "external_marks", nullable = false, precision = 5, scale = 2)
    private BigDecimal externalMarks;

    @Column(name = "practical_marks", nullable = false, precision = 5, scale = 2)
    private BigDecimal practicalMarks;

    @Column(name = "total_marks", nullable = false, precision = 6, scale = 2)
    private BigDecimal totalMarks;

    @Column(length = 20)
    private String grade;

    @Column(length = 500)
    private String remarks;
}
