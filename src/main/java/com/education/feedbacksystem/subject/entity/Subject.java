package com.education.feedbacksystem.subject.entity;

import com.education.feedbacksystem.classmanagement.entity.ClassSchedule;
import com.education.feedbacksystem.common.entity.BaseEntity;
import com.education.feedbacksystem.complaint.entity.Complaint;
import com.education.feedbacksystem.institution.entity.Department;
import com.education.feedbacksystem.student.entity.StudentEnrollment;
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
        name = "subjects",
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_subject_department_name_semester", columnNames = {"department_id", "name", "semester"})
        }
)
public class Subject extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false)
    private Integer semester;

    @OneToMany(mappedBy = "subject", cascade = CascadeType.ALL, orphanRemoval = false)
    private Set<StudentEnrollment> enrollments = new LinkedHashSet<>();

    @OneToMany(mappedBy = "subject")
    private Set<ClassSchedule> classSchedules = new LinkedHashSet<>();

    @OneToMany(mappedBy = "subject")
    private Set<Complaint> complaints = new LinkedHashSet<>();
}
