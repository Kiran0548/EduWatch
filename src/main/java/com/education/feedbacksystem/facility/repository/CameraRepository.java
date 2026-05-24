package com.education.feedbacksystem.facility.repository;

import com.education.feedbacksystem.facility.entity.Camera;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CameraRepository extends JpaRepository<Camera, UUID> {

    Optional<Camera> findByCameraCode(String cameraCode);

    boolean existsByCameraCodeIgnoreCaseAndIdNot(String cameraCode, UUID id);
}
