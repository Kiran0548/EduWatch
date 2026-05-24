package com.education.feedbacksystem.complaint.entity;

import com.education.feedbacksystem.action.entity.ActionTaken;
import com.education.feedbacksystem.classmanagement.entity.ClassSchedule;
import com.education.feedbacksystem.common.entity.BaseEntity;
import com.education.feedbacksystem.common.enums.ComplaintCategory;
import com.education.feedbacksystem.common.enums.ComplaintStatus;
import com.education.feedbacksystem.evidence.entity.EvidenceRequest;
import com.education.feedbacksystem.student.entity.Student;
import com.education.feedbacksystem.subject.entity.Subject;
import com.education.feedbacksystem.teacher.entity.Teacher;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "complaints")
public class Complaint extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_schedule_id")
    private ClassSchedule classSchedule;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ComplaintCategory category;

    @Column(name = "complaint_text", nullable = false, columnDefinition = "TEXT")
    private String complaintText;

    @Column(name = "anonymous_flag", nullable = false)
    private Boolean anonymousFlag = Boolean.TRUE;

    @Column(name = "incident_date", nullable = false)
    private LocalDate incidentDate;

    @Column(name = "incident_time")
    private LocalTime incidentTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ComplaintStatus status = ComplaintStatus.SUBMITTED;

    @OneToMany(mappedBy = "complaint")
    private Set<ComplaintAttachment> attachments = new LinkedHashSet<>();

    @OneToMany(mappedBy = "complaint")
    private Set<ComplaintStatusHistory> statusHistory = new LinkedHashSet<>();

    @OneToMany(mappedBy = "complaint")
    private Set<EvidenceRequest> evidenceRequests = new LinkedHashSet<>();

    @OneToMany(mappedBy = "complaint")
    private Set<ActionTaken> actionsTaken = new LinkedHashSet<>();
}
