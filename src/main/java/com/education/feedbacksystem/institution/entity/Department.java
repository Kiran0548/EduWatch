package com.education.feedbacksystem.institution.entity;

import com.education.feedbacksystem.common.entity.BaseEntity;
import com.education.feedbacksystem.student.entity.Student;
import com.education.feedbacksystem.subject.entity.Subject;
import com.education.feedbacksystem.teacher.entity.Teacher;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "departments",
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_department_college_name", columnNames = {"college_id", "name"})
        }
)
public class Department extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "college_id", nullable = false)
    private College college;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 50)
    private String code;

    @OneToMany(mappedBy = "department")
    private Set<Teacher> teachers = new LinkedHashSet<>();

    @OneToMany(mappedBy = "department")
    private Set<Student> students = new LinkedHashSet<>();

    @OneToMany(mappedBy = "department", cascade = CascadeType.ALL, orphanRemoval = false)
    private Set<Subject> subjects = new LinkedHashSet<>();
}
