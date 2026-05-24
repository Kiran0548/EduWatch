package com.education.feedbacksystem.institution.entity;

import com.education.feedbacksystem.common.entity.BaseEntity;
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
        name = "universities",
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_university_state_name", columnNames = {"state_id", "name"})
        }
)
public class University extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "state_id", nullable = false)
    private State state;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(length = 500)
    private String address;

    @OneToMany(mappedBy = "university", cascade = CascadeType.ALL, orphanRemoval = false)
    private Set<College> colleges = new LinkedHashSet<>();

    @OneToMany(mappedBy = "university")
    private Set<User> users = new LinkedHashSet<>();
}
