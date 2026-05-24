package com.education.feedbacksystem.catalog.service;

import com.education.feedbacksystem.catalog.dto.CatalogAssignmentResponse;
import com.education.feedbacksystem.catalog.dto.CatalogCollegeResponse;
import com.education.feedbacksystem.catalog.dto.CatalogTeacherResponse;
import com.education.feedbacksystem.classmanagement.entity.ClassSchedule;
import com.education.feedbacksystem.classmanagement.repository.ClassScheduleRepository;
import com.education.feedbacksystem.common.exception.ResourceNotFoundException;
import com.education.feedbacksystem.institution.entity.College;
import com.education.feedbacksystem.institution.repository.CollegeRepository;
import com.education.feedbacksystem.teacher.entity.Teacher;
import com.education.feedbacksystem.teacher.repository.TeacherRepository;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogService {

    private final CollegeRepository collegeRepository;
    private final TeacherRepository teacherRepository;
    private final ClassScheduleRepository classScheduleRepository;

    public List<CatalogCollegeResponse> getColleges(UUID stateId, UUID districtId) {
        List<College> colleges;
        if (districtId != null) {
            colleges = collegeRepository.findByDistrictIdOrderByNameAsc(districtId);
        } else if (stateId != null) {
            colleges = collegeRepository.findByDistrictStateIdOrderByNameAsc(stateId);
        } else {
            colleges = collegeRepository.findAll().stream()
                    .sorted(Comparator.comparing(College::getName, String.CASE_INSENSITIVE_ORDER))
                    .toList();
        }
        return colleges.stream()
                .map(this::toCollegeResponse)
                .toList();
    }

    public List<CatalogTeacherResponse> getCollegeTeachers(UUID collegeId) {
        College college = collegeRepository.findById(collegeId)
                .orElseThrow(() -> new ResourceNotFoundException("College not found."));

        return teacherRepository.findAll().stream()
                .filter(teacher -> teacher.getCollege().getId().equals(college.getId()))
                .sorted(Comparator.comparing(teacher -> teacher.getUser().getFullName(), String.CASE_INSENSITIVE_ORDER))
                .map(this::toTeacherResponse)
                .toList();
    }

    public List<CatalogAssignmentResponse> getTeacherAssignments(UUID teacherId) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found."));

        return classScheduleRepository.findAll().stream()
                .filter(schedule -> schedule.getTeacher().getId().equals(teacher.getId()))
                .sorted(Comparator
                        .comparing(ClassSchedule::getScheduledDay)
                        .thenComparing(ClassSchedule::getStartTime))
                .map(this::toAssignmentResponse)
                .toList();
    }

    private CatalogCollegeResponse toCollegeResponse(College college) {
        return CatalogCollegeResponse.builder()
                .id(college.getId())
                .name(college.getName())
                .code(college.getCode())
                .address(college.getAddress())
                .universityId(college.getUniversity().getId())
                .universityName(college.getUniversity().getName())
                .stateId(college.getDistrict().getState().getId())
                .stateName(college.getDistrict().getState().getName())
                .districtId(college.getDistrict().getId())
                .districtName(college.getDistrict().getName())
                .teacherCount(college.getTeachers().size())
                .departmentCount(college.getDepartments().size())
                .build();
    }

    private CatalogTeacherResponse toTeacherResponse(Teacher teacher) {
        return CatalogTeacherResponse.builder()
                .id(teacher.getId())
                .fullName(teacher.getUser().getFullName())
                .designation(teacher.getDesignation())
                .employeeCode(teacher.getEmployeeCode())
                .collegeId(teacher.getCollege().getId())
                .collegeName(teacher.getCollege().getName())
                .districtId(teacher.getCollege().getDistrict().getId())
                .districtName(teacher.getCollege().getDistrict().getName())
                .departmentId(teacher.getDepartment().getId())
                .departmentName(teacher.getDepartment().getName())
                .assignmentCount(teacher.getClassSchedules().size())
                .build();
    }

    private CatalogAssignmentResponse toAssignmentResponse(ClassSchedule schedule) {
        return CatalogAssignmentResponse.builder()
                .classScheduleId(schedule.getId())
                .teacherId(schedule.getTeacher().getId())
                .teacherName(schedule.getTeacher().getUser().getFullName())
                .collegeId(schedule.getCollege().getId())
                .collegeName(schedule.getCollege().getName())
                .districtId(schedule.getCollege().getDistrict().getId())
                .districtName(schedule.getCollege().getDistrict().getName())
                .departmentId(schedule.getSubject().getDepartment().getId())
                .departmentName(schedule.getSubject().getDepartment().getName())
                .subjectId(schedule.getSubject().getId())
                .subjectName(schedule.getSubject().getName())
                .subjectCode(schedule.getSubject().getCode())
                .semester(schedule.getSubject().getSemester())
                .section(schedule.getSection())
                .scheduledDay(schedule.getScheduledDay())
                .startTime(schedule.getStartTime())
                .endTime(schedule.getEndTime())
                .classroomId(schedule.getClassroom().getId())
                .classroomDisplayName(schedule.getClassroom().getDisplayName())
                .build();
    }
}
