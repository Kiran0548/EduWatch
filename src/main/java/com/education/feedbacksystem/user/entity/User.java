package com.education.feedbacksystem.user.entity;

import com.education.feedbacksystem.action.entity.ActionTaken;
import com.education.feedbacksystem.common.entity.BaseEntity;
import com.education.feedbacksystem.common.enums.UserRole;
import com.education.feedbacksystem.common.enums.UserStatus;
import com.education.feedbacksystem.complaint.entity.ComplaintStatusHistory;
import com.education.feedbacksystem.evidence.entity.CameraAccessLog;
import com.education.feedbacksystem.evidence.entity.EvidenceRequest;
import com.education.feedbacksystem.institution.entity.College;
import com.education.feedbacksystem.institution.entity.State;
import com.education.feedbacksystem.institution.entity.University;
import com.education.feedbacksystem.student.entity.Student;
import com.education.feedbacksystem.teacher.entity.Teacher;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "app_users")
public class User extends BaseEntity {

    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    @Column(nullable = false, unique = true, length = 200)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private UserStatus status = UserStatus.ACTIVE;

    @Column(name = "must_change_password", nullable = false)
    private boolean mustChangePassword;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "state_id")
    private State state;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "university_id")
    private University university;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "college_id")
    private College college;

    @OneToOne(mappedBy = "user")
    private Teacher teacher;

    @OneToOne(mappedBy = "user")
    private Student student;

    @OneToMany(mappedBy = "updatedBy")
    private Set<ComplaintStatusHistory> statusLogs = new LinkedHashSet<>();

    @OneToMany(mappedBy = "requestedBy")
    private Set<EvidenceRequest> evidenceRequests = new LinkedHashSet<>();

    @OneToMany(mappedBy = "accessedBy")
    private Set<CameraAccessLog> cameraAccessLogs = new LinkedHashSet<>();

    @OneToMany(mappedBy = "approvedBy")
    private Set<ActionTaken> approvedActions = new LinkedHashSet<>();
}
