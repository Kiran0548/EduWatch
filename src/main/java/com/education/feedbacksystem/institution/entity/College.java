package com.education.feedbacksystem.institution.entity;

import com.education.feedbacksystem.classmanagement.entity.ClassSchedule;
import com.education.feedbacksystem.common.entity.BaseEntity;
import com.education.feedbacksystem.student.entity.Student;
import com.education.feedbacksystem.teacher.entity.Teacher;
import com.education.feedbacksystem.user.entity.User;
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
        name = "colleges",
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_college_district_name", columnNames = {"district_id", "name"})
        }
)
public class College extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "university_id", nullable = false)
    private University university;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "district_id", nullable = false)
    private District district;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(length = 500)
    private String address;

    @OneToMany(mappedBy = "college", cascade = CascadeType.ALL, orphanRemoval = false)
    private Set<Department> departments = new LinkedHashSet<>();

    @OneToMany(mappedBy = "college")
    private Set<Teacher> teachers = new LinkedHashSet<>();

    @OneToMany(mappedBy = "college")
    private Set<Student> students = new LinkedHashSet<>();

    @OneToMany(mappedBy = "college")
    private Set<ClassSchedule> classSchedules = new LinkedHashSet<>();

    @OneToMany(mappedBy = "college")
    private Set<User> users = new LinkedHashSet<>();
}
