package com.education.feedbacksystem.institution.entity;

import com.education.feedbacksystem.common.entity.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "states")
public class State extends BaseEntity {

    @Column(nullable = false, unique = true, length = 150)
    private String name;

    @Column(unique = true, length = 50)
    private String code;

    @OneToMany(mappedBy = "state", cascade = CascadeType.ALL, orphanRemoval = false)
    private Set<District> districts = new LinkedHashSet<>();

    @OneToMany(mappedBy = "state", cascade = CascadeType.ALL, orphanRemoval = false)
    private Set<University> universities = new LinkedHashSet<>();
}
