package com.education.feedbacksystem.attendance.entity;

import com.education.feedbacksystem.classmanagement.entity.ClassSchedule;
import com.education.feedbacksystem.common.entity.BaseEntity;
import com.education.feedbacksystem.common.enums.AttendanceStatus;
import com.education.feedbacksystem.student.entity.Student;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "attendance_records",
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_attendance_class_student_date", columnNames = {"class_schedule_id", "student_id", "class_date"})
        }
)
public class AttendanceRecord extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "class_schedule_id", nullable = false)
    private ClassSchedule classSchedule;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "class_date", nullable = false)
    private LocalDate classDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AttendanceStatus status;
}
