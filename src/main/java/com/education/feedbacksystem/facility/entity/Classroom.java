package com.education.feedbacksystem.facility.entity;

import com.education.feedbacksystem.classmanagement.entity.ClassSchedule;
import com.education.feedbacksystem.common.entity.BaseEntity;
import com.education.feedbacksystem.institution.entity.College;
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
        name = "classrooms",
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_classroom_college_room", columnNames = {"college_id", "room_number"})
        }
)
public class Classroom extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "college_id", nullable = false)
    private College college;

    @Column(name = "building_name", nullable = false, length = 150)
    private String buildingName;

    @Column(length = 50)
    private String floor;

    @Column(name = "room_number", nullable = false, length = 50)
    private String roomNumber;

    @Column(name = "display_name", nullable = false, length = 200)
    private String displayName;

    @OneToMany(mappedBy = "classroom", cascade = CascadeType.ALL, orphanRemoval = false)
    private Set<Camera> cameras = new LinkedHashSet<>();

    @OneToMany(mappedBy = "classroom")
    private Set<ClassSchedule> classSchedules = new LinkedHashSet<>();
}
