package com.education.feedbacksystem.facility.service;

import com.education.feedbacksystem.common.exception.BadRequestException;
import com.education.feedbacksystem.common.exception.ResourceNotFoundException;
import com.education.feedbacksystem.common.enums.UserRole;
import com.education.feedbacksystem.facility.dto.CameraResponse;
import com.education.feedbacksystem.facility.dto.ClassroomResponse;
import com.education.feedbacksystem.facility.dto.CreateCameraRequest;
import com.education.feedbacksystem.facility.dto.CreateClassroomRequest;
import com.education.feedbacksystem.facility.dto.UpdateCameraRequest;
import com.education.feedbacksystem.facility.entity.Camera;
import com.education.feedbacksystem.facility.entity.Classroom;
import com.education.feedbacksystem.facility.repository.CameraRepository;
import com.education.feedbacksystem.facility.repository.ClassroomRepository;
import com.education.feedbacksystem.institution.entity.College;
import com.education.feedbacksystem.institution.repository.CollegeRepository;
import com.education.feedbacksystem.security.CustomUserDetails;
import com.education.feedbacksystem.user.entity.User;
import com.education.feedbacksystem.user.repository.UserRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class FacilityService {

    private final ClassroomRepository classroomRepository;
    private final CameraRepository cameraRepository;
    private final CollegeRepository collegeRepository;
    private final UserRepository userRepository;

    public ClassroomResponse createClassroom(CustomUserDetails currentUser, CreateClassroomRequest request) {
        User user = getUser(currentUser.getUserId());
        College college = getCollege(request.getCollegeId());
        ensureCollegeAccess(user, college);

        if (classroomRepository.existsByCollegeIdAndRoomNumberIgnoreCase(college.getId(), request.getRoomNumber().trim())) {
            throw new BadRequestException("Classroom with this room number already exists in the selected college.");
        }

        Classroom classroom = new Classroom();
        classroom.setCollege(college);
        classroom.setBuildingName(request.getBuildingName().trim());
        classroom.setFloor(normalize(request.getFloor()));
        classroom.setRoomNumber(request.getRoomNumber().trim());
        classroom.setDisplayName(request.getDisplayName().trim());
        return toClassroomResponse(classroomRepository.save(classroom));
    }

    @Transactional(readOnly = true)
    public List<ClassroomResponse> getClassrooms(CustomUserDetails currentUser) {
        User user = getUser(currentUser.getUserId());
        return classroomRepository.findAll().stream()
                .filter(classroom -> canAccessCollege(user, classroom.getCollege()))
                .map(this::toClassroomResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClassroomResponse getClassroom(CustomUserDetails currentUser, UUID classroomId) {
        User user = getUser(currentUser.getUserId());
        Classroom classroom = getClassroomEntity(classroomId);
        ensureCollegeAccess(user, classroom.getCollege());
        return toClassroomResponse(classroom);
    }

    public CameraResponse createCamera(CustomUserDetails currentUser, CreateCameraRequest request) {
        User user = getUser(currentUser.getUserId());
        cameraRepository.findByCameraCode(request.getCameraCode().trim())
                .ifPresent(existing -> {
                    throw new BadRequestException("Camera with this code already exists.");
                });

        Classroom classroom = getClassroomEntity(request.getClassroomId());
        ensureCollegeAccess(user, classroom.getCollege());

        Camera camera = new Camera();
        camera.setClassroom(classroom);
        camera.setCameraCode(request.getCameraCode().trim());
        camera.setVendorName(normalize(request.getVendorName()));
        camera.setStreamReference(request.getStreamReference().trim());
        camera.setStatus(request.getStatus());
        camera.setRetentionDays(request.getRetentionDays());
        return toCameraResponse(cameraRepository.save(camera));
    }

    public CameraResponse updateCamera(CustomUserDetails currentUser, UUID cameraId, UpdateCameraRequest request) {
        User user = getUser(currentUser.getUserId());
        Camera camera = getCameraEntity(cameraId);
        Classroom classroom = getClassroomEntity(request.getClassroomId());

        ensureCollegeAccess(user, camera.getClassroom().getCollege());
        ensureCollegeAccess(user, classroom.getCollege());

        if (cameraRepository.existsByCameraCodeIgnoreCaseAndIdNot(request.getCameraCode().trim(), cameraId)) {
            throw new BadRequestException("Camera with this code already exists.");
        }

        camera.setClassroom(classroom);
        camera.setCameraCode(request.getCameraCode().trim());
        camera.setVendorName(normalize(request.getVendorName()));
        camera.setStreamReference(request.getStreamReference().trim());
        camera.setStatus(request.getStatus());
        camera.setRetentionDays(request.getRetentionDays());
        return toCameraResponse(cameraRepository.save(camera));
    }

    @Transactional(readOnly = true)
    public List<CameraResponse> getCameras(CustomUserDetails currentUser) {
        User user = getUser(currentUser.getUserId());
        return cameraRepository.findAll().stream()
                .filter(camera -> canAccessCollege(user, camera.getClassroom().getCollege()))
                .map(this::toCameraResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CameraResponse getCamera(CustomUserDetails currentUser, UUID cameraId) {
        User user = getUser(currentUser.getUserId());
        Camera camera = getCameraEntity(cameraId);
        ensureCollegeAccess(user, camera.getClassroom().getCollege());
        return toCameraResponse(camera);
    }

    public Classroom getClassroomEntity(UUID classroomId) {
        return classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found."));
    }

    public Camera getCameraEntity(UUID cameraId) {
        return cameraRepository.findById(cameraId)
                .orElseThrow(() -> new ResourceNotFoundException("Camera not found."));
    }

    private College getCollege(UUID collegeId) {
        return collegeRepository.findById(collegeId)
                .orElseThrow(() -> new ResourceNotFoundException("College not found."));
    }

    private User getUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private ClassroomResponse toClassroomResponse(Classroom classroom) {
        return ClassroomResponse.builder()
                .id(classroom.getId())
                .collegeId(classroom.getCollege().getId())
                .collegeName(classroom.getCollege().getName())
                .buildingName(classroom.getBuildingName())
                .floor(classroom.getFloor())
                .roomNumber(classroom.getRoomNumber())
                .displayName(classroom.getDisplayName())
                .createdAt(classroom.getCreatedAt())
                .updatedAt(classroom.getUpdatedAt())
                .build();
    }

    private CameraResponse toCameraResponse(Camera camera) {
        return CameraResponse.builder()
                .id(camera.getId())
                .classroomId(camera.getClassroom().getId())
                .classroomDisplayName(camera.getClassroom().getDisplayName())
                .collegeId(camera.getClassroom().getCollege().getId())
                .collegeName(camera.getClassroom().getCollege().getName())
                .cameraCode(camera.getCameraCode())
                .vendorName(camera.getVendorName())
                .streamReference(camera.getStreamReference())
                .status(camera.getStatus())
                .retentionDays(camera.getRetentionDays())
                .createdAt(camera.getCreatedAt())
                .updatedAt(camera.getUpdatedAt())
                .build();
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private void ensureCollegeAccess(User user, College college) {
        if (!canAccessCollege(user, college)) {
            throw new AccessDeniedException("You are not allowed to access this facility resource.");
        }
    }

    private boolean canAccessCollege(User user, College college) {
        return switch (user.getRole()) {
            case SUPER_ADMIN -> true;
            case STATE_ADMIN, STATE_REVIEW_TEAM, REVIEW_SUPERVISOR -> user.getState() != null
                    && user.getState().getId().equals(college.getUniversity().getState().getId());
            case UNIVERSITY_ADMIN -> user.getUniversity() != null
                    && user.getUniversity().getId().equals(college.getUniversity().getId());
            case COLLEGE_ADMIN -> user.getCollege() != null
                    && user.getCollege().getId().equals(college.getId());
            default -> false;
        };
    }
}
