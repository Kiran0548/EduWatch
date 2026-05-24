package com.education.feedbacksystem.classmanagement.entity;

import com.education.feedbacksystem.attendance.entity.AttendanceRecord;
import com.education.feedbacksystem.common.entity.BaseEntity;
import com.education.feedbacksystem.complaint.entity.Complaint;
import com.education.feedbacksystem.facility.entity.Classroom;
import com.education.feedbacksystem.institution.entity.College;
import com.education.feedbacksystem.subject.entity.Subject;
import com.education.feedbacksystem.teacher.entity.Teacher;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalTime;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "class_schedules")
public class ClassSchedule extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "college_id", nullable = false)
    private College college;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "classroom_id", nullable = false)
    private Classroom classroom;

    @Column(nullable = false, length = 50)
    private String section;

    @Column(name = "room_number", length = 50)
    private String roomNumber;

    @Column(name = "scheduled_day", nullable = false)
    private Integer scheduledDay;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @OneToMany(mappedBy = "classSchedule")
    private Set<AttendanceRecord> attendanceRecords = new LinkedHashSet<>();

    @OneToMany(mappedBy = "classSchedule")
    private Set<Complaint> complaints = new LinkedHashSet<>();
}
