package com.education.feedbacksystem.institution.service;

import com.education.feedbacksystem.common.exception.BadRequestException;
import com.education.feedbacksystem.common.exception.ResourceNotFoundException;
import com.education.feedbacksystem.institution.dto.CollegeResponse;
import com.education.feedbacksystem.institution.dto.CreateCollegeRequest;
import com.education.feedbacksystem.institution.dto.CreateDistrictRequest;
import com.education.feedbacksystem.institution.dto.CreateDepartmentRequest;
import com.education.feedbacksystem.institution.dto.CreateStateRequest;
import com.education.feedbacksystem.institution.dto.CreateUniversityRequest;
import com.education.feedbacksystem.institution.dto.DepartmentResponse;
import com.education.feedbacksystem.institution.dto.DistrictResponse;
import com.education.feedbacksystem.institution.dto.StateResponse;
import com.education.feedbacksystem.institution.dto.UniversityResponse;
import com.education.feedbacksystem.institution.entity.College;
import com.education.feedbacksystem.institution.entity.Department;
import com.education.feedbacksystem.institution.entity.District;
import com.education.feedbacksystem.institution.entity.State;
import com.education.feedbacksystem.institution.entity.University;
import com.education.feedbacksystem.institution.repository.CollegeRepository;
import com.education.feedbacksystem.institution.repository.DepartmentRepository;
import com.education.feedbacksystem.institution.repository.DistrictRepository;
import com.education.feedbacksystem.institution.repository.StateRepository;
import com.education.feedbacksystem.institution.repository.UniversityRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class InstitutionService {

    private final StateRepository stateRepository;
    private final UniversityRepository universityRepository;
    private final CollegeRepository collegeRepository;
    private final DepartmentRepository departmentRepository;
    private final DistrictRepository districtRepository;

    public StateResponse createState(CreateStateRequest request) {
        stateRepository.findByNameIgnoreCase(request.getName().trim())
                .ifPresent(existing -> {
                    throw new BadRequestException("State with this name already exists.");
                });

        State state = new State();
        state.setName(request.getName().trim());
        state.setCode(normalize(request.getCode()));

        return toStateResponse(stateRepository.save(state));
    }

    @Transactional(readOnly = true)
    public List<StateResponse> getStates() {
        return stateRepository.findAll().stream()
                .map(this::toStateResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StateResponse getState(UUID stateId) {
        return toStateResponse(getStateEntity(stateId));
    }

    public UniversityResponse createUniversity(CreateUniversityRequest request) {
        universityRepository.findByCode(request.getCode().trim())
                .ifPresent(existing -> {
                    throw new BadRequestException("University with this code already exists.");
                });

        State state = getStateEntity(request.getStateId());

        University university = new University();
        university.setState(state);
        university.setName(request.getName().trim());
        university.setCode(request.getCode().trim());
        university.setAddress(normalize(request.getAddress()));

        return toUniversityResponse(universityRepository.save(university));
    }

    public DistrictResponse createDistrict(CreateDistrictRequest request) {
        State state = getStateEntity(request.getStateId());

        districtRepository.findByStateIdAndNameIgnoreCase(state.getId(), request.getName().trim())
                .ifPresent(existing -> {
                    throw new BadRequestException("District with this name already exists in the selected state.");
                });

        District district = new District();
        district.setState(state);
        district.setName(request.getName().trim());
        district.setCode(normalize(request.getCode()));

        return toDistrictResponse(districtRepository.save(district));
    }

    @Transactional(readOnly = true)
    public List<DistrictResponse> getDistricts(UUID stateId) {
        List<District> districts = stateId == null
                ? districtRepository.findAll()
                : districtRepository.findByStateIdOrderByNameAsc(stateId);

        return districts.stream()
                .map(this::toDistrictResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DistrictResponse getDistrict(UUID districtId) {
        return toDistrictResponse(getDistrictEntity(districtId));
    }

    @Transactional(readOnly = true)
    public List<UniversityResponse> getUniversities() {
        return universityRepository.findAll().stream()
                .map(this::toUniversityResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UniversityResponse getUniversity(UUID universityId) {
        return toUniversityResponse(getUniversityEntity(universityId));
    }

    public CollegeResponse createCollege(CreateCollegeRequest request) {
        collegeRepository.findByCode(request.getCode().trim())
                .ifPresent(existing -> {
                    throw new BadRequestException("College with this code already exists.");
                });

        University university = getUniversityEntity(request.getUniversityId());
        District district = getDistrictEntity(request.getDistrictId());

        if (!district.getState().getId().equals(university.getState().getId())) {
            throw new BadRequestException("District does not belong to the selected university state.");
        }

        College college = new College();
        college.setUniversity(university);
        college.setDistrict(district);
        college.setName(request.getName().trim());
        college.setCode(request.getCode().trim());
        college.setAddress(normalize(request.getAddress()));

        return toCollegeResponse(collegeRepository.save(college));
    }

    @Transactional(readOnly = true)
    public List<CollegeResponse> getColleges() {
        return collegeRepository.findAll().stream()
                .map(this::toCollegeResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CollegeResponse getCollege(UUID collegeId) {
        return toCollegeResponse(getCollegeEntity(collegeId));
    }

    public DepartmentResponse createDepartment(CreateDepartmentRequest request) {
        College college = getCollegeEntity(request.getCollegeId());

        if (departmentRepository.existsByCollegeIdAndNameIgnoreCase(college.getId(), request.getName().trim())) {
            throw new BadRequestException("Department with this name already exists in this college.");
        }

        Department department = new Department();
        department.setCollege(college);
        department.setName(request.getName().trim());
        department.setCode(normalize(request.getCode()));

        return toDepartmentResponse(departmentRepository.save(department));
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> getDepartments() {
        return departmentRepository.findAll().stream()
                .map(this::toDepartmentResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse getDepartment(UUID departmentId) {
        return toDepartmentResponse(getDepartmentEntity(departmentId));
    }

    private State getStateEntity(UUID stateId) {
        return stateRepository.findById(stateId)
                .orElseThrow(() -> new ResourceNotFoundException("State not found."));
    }

    private University getUniversityEntity(UUID universityId) {
        return universityRepository.findById(universityId)
                .orElseThrow(() -> new ResourceNotFoundException("University not found."));
    }

    private College getCollegeEntity(UUID collegeId) {
        return collegeRepository.findById(collegeId)
                .orElseThrow(() -> new ResourceNotFoundException("College not found."));
    }

    private District getDistrictEntity(UUID districtId) {
        return districtRepository.findById(districtId)
                .orElseThrow(() -> new ResourceNotFoundException("District not found."));
    }

    private Department getDepartmentEntity(UUID departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found."));
    }

    private StateResponse toStateResponse(State state) {
        return StateResponse.builder()
                .id(state.getId())
                .name(state.getName())
                .code(state.getCode())
                .createdAt(state.getCreatedAt())
                .updatedAt(state.getUpdatedAt())
                .build();
    }

    private UniversityResponse toUniversityResponse(University university) {
        return UniversityResponse.builder()
                .id(university.getId())
                .name(university.getName())
                .code(university.getCode())
                .address(university.getAddress())
                .stateId(university.getState().getId())
                .stateName(university.getState().getName())
                .createdAt(university.getCreatedAt())
                .updatedAt(university.getUpdatedAt())
                .build();
    }

    private CollegeResponse toCollegeResponse(College college) {
        return CollegeResponse.builder()
                .id(college.getId())
                .name(college.getName())
                .code(college.getCode())
                .address(college.getAddress())
                .universityId(college.getUniversity().getId())
                .universityName(college.getUniversity().getName())
                .districtId(college.getDistrict().getId())
                .districtName(college.getDistrict().getName())
                .stateId(college.getDistrict().getState().getId())
                .stateName(college.getDistrict().getState().getName())
                .createdAt(college.getCreatedAt())
                .updatedAt(college.getUpdatedAt())
                .build();
    }

    private DistrictResponse toDistrictResponse(District district) {
        return DistrictResponse.builder()
                .id(district.getId())
                .stateId(district.getState().getId())
                .stateName(district.getState().getName())
                .name(district.getName())
                .code(district.getCode())
                .createdAt(district.getCreatedAt())
                .updatedAt(district.getUpdatedAt())
                .build();
    }

    private DepartmentResponse toDepartmentResponse(Department department) {
        return DepartmentResponse.builder()
                .id(department.getId())
                .name(department.getName())
                .code(department.getCode())
                .collegeId(department.getCollege().getId())
                .collegeName(department.getCollege().getName())
                .createdAt(department.getCreatedAt())
                .updatedAt(department.getUpdatedAt())
                .build();
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
