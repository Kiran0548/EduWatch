package com.education.feedbacksystem.teacher.entity;

import com.education.feedbacksystem.classmanagement.entity.ClassSchedule;
import com.education.feedbacksystem.common.entity.BaseEntity;
import com.education.feedbacksystem.complaint.entity.Complaint;
import com.education.feedbacksystem.institution.entity.College;
import com.education.feedbacksystem.institution.entity.Department;
import com.education.feedbacksystem.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "teachers")
public class Teacher extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "college_id", nullable = false)
    private College college;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Column(name = "employee_code", nullable = false, unique = true, length = 50)
    private String employeeCode;

    @Column(length = 150)
    private String designation;

    @OneToMany(mappedBy = "teacher")
    private Set<ClassSchedule> classSchedules = new LinkedHashSet<>();

    @OneToMany(mappedBy = "teacher")
    private Set<Complaint> complaints = new LinkedHashSet<>();
}
