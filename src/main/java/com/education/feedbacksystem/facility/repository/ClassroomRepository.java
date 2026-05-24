package com.education.feedbacksystem.facility.repository;

import com.education.feedbacksystem.facility.entity.Classroom;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClassroomRepository extends JpaRepository<Classroom, UUID> {

    boolean existsByCollegeIdAndRoomNumberIgnoreCase(UUID collegeId, String roomNumber);
}
