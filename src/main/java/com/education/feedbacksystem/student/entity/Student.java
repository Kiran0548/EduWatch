package com.education.feedbacksystem.student.entity;

import com.education.feedbacksystem.common.entity.BaseEntity;
import com.education.feedbacksystem.complaint.entity.Complaint;
import com.education.feedbacksystem.institution.entity.College;
import com.education.feedbacksystem.institution.entity.Department;
import com.education.feedbacksystem.attendance.entity.AttendanceRecord;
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
@Table(name = "students")
public class Student extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "college_id", nullable = false)
    private College college;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Column(name = "roll_number", nullable = false, unique = true, length = 50)
    private String rollNumber;

    @Column(name = "appaar_id", unique = true, length = 100)
    private String appaarId;

    @Column(nullable = false)
    private Integer semester;

    @Column(nullable = false, length = 50)
    private String section;

    @OneToMany(mappedBy = "student")
    private Set<StudentEnrollment> enrollments = new LinkedHashSet<>();

    @OneToMany(mappedBy = "student")
    private Set<AttendanceRecord> attendanceRecords = new LinkedHashSet<>();

    @OneToMany(mappedBy = "student")
    private Set<Complaint> complaints = new LinkedHashSet<>();
}
