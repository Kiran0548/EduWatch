package com.education.feedbacksystem.report.service;

import com.education.feedbacksystem.common.enums.ComplaintStatus;
import com.education.feedbacksystem.common.exception.ResourceNotFoundException;
import com.education.feedbacksystem.complaint.entity.Complaint;
import com.education.feedbacksystem.complaint.repository.ComplaintRepository;
import com.education.feedbacksystem.complaint.repository.ComplaintSpecifications;
import com.education.feedbacksystem.institution.entity.College;
import com.education.feedbacksystem.institution.repository.CollegeRepository;
import com.education.feedbacksystem.report.dto.CollegeComplaintReportResponse;
import com.education.feedbacksystem.report.dto.ComplaintOverviewResponse;
import com.education.feedbacksystem.report.dto.TeacherComplaintReportResponse;
import com.education.feedbacksystem.security.CustomUserDetails;
import com.education.feedbacksystem.teacher.entity.Teacher;
import com.education.feedbacksystem.teacher.repository.TeacherRepository;
import com.education.feedbacksystem.user.entity.User;
import com.education.feedbacksystem.user.repository.UserRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {

    private final ComplaintRepository complaintRepository;
    private final TeacherRepository teacherRepository;
    private final CollegeRepository collegeRepository;
    private final UserRepository userRepository;

    public ComplaintOverviewResponse getComplaintOverview(CustomUserDetails currentUser) {
        User user = getUser(currentUser.getUserId());
        List<Complaint> complaints = complaintRepository.findAll(ComplaintSpecifications.withinUserScope(user));
        return buildOverview(complaints);
    }

    public TeacherComplaintReportResponse getTeacherComplaintReport(CustomUserDetails currentUser, UUID teacherId) {
        User user = getUser(currentUser.getUserId());
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found."));

        ensureTeacherAccess(user, teacher);

        List<Complaint> complaints = complaintRepository.findAll(
                Specification.allOf(
                        ComplaintSpecifications.withinUserScope(user),
                        (root, query, cb) -> cb.equal(root.get("teacher").get("id"), teacherId)
                )
        );

        return TeacherComplaintReportResponse.builder()
                .teacherId(teacher.getId())
                .teacherName(teacher.getUser().getFullName())
                .employeeCode(teacher.getEmployeeCode())
                .collegeName(teacher.getCollege().getName())
                .departmentName(teacher.getDepartment().getName())
                .totalComplaints(complaints.size())
                .submittedCount(countByStatus(complaints, ComplaintStatus.SUBMITTED))
                .underReviewCount(countByStatus(complaints, ComplaintStatus.UNDER_REVIEW))
                .verifiedCount(countByStatus(complaints, ComplaintStatus.VERIFIED))
                .rejectedCount(countByStatus(complaints, ComplaintStatus.REJECTED))
                .actionTakenCount(countByStatus(complaints, ComplaintStatus.ACTION_TAKEN))
                .closedCount(countByStatus(complaints, ComplaintStatus.CLOSED))
                .build();
    }

    public CollegeComplaintReportResponse getCollegeComplaintReport(CustomUserDetails currentUser, UUID collegeId) {
        User user = getUser(currentUser.getUserId());
        College college = collegeRepository.findById(collegeId)
                .orElseThrow(() -> new ResourceNotFoundException("College not found."));

        ensureCollegeAccess(user, college);

        List<Complaint> complaints = complaintRepository.findAll(
                Specification.allOf(
                        ComplaintSpecifications.withinUserScope(user),
                        (root, query, cb) -> cb.equal(root.get("teacher").get("college").get("id"), collegeId)
                )
        );

        return CollegeComplaintReportResponse.builder()
                .collegeId(college.getId())
                .collegeName(college.getName())
                .universityName(college.getUniversity().getName())
                .totalComplaints(complaints.size())
                .submittedCount(countByStatus(complaints, ComplaintStatus.SUBMITTED))
                .underReviewCount(countByStatus(complaints, ComplaintStatus.UNDER_REVIEW))
                .evidenceRequestedCount(countByStatus(complaints, ComplaintStatus.EVIDENCE_REQUESTED))
                .verifiedCount(countByStatus(complaints, ComplaintStatus.VERIFIED))
                .rejectedCount(countByStatus(complaints, ComplaintStatus.REJECTED))
                .actionTakenCount(countByStatus(complaints, ComplaintStatus.ACTION_TAKEN))
                .closedCount(countByStatus(complaints, ComplaintStatus.CLOSED))
                .build();
    }

    private ComplaintOverviewResponse buildOverview(List<Complaint> complaints) {
        return ComplaintOverviewResponse.builder()
                .totalComplaints(complaints.size())
                .submittedCount(countByStatus(complaints, ComplaintStatus.SUBMITTED))
                .underReviewCount(countByStatus(complaints, ComplaintStatus.UNDER_REVIEW))
                .evidenceRequestedCount(countByStatus(complaints, ComplaintStatus.EVIDENCE_REQUESTED))
                .verifiedCount(countByStatus(complaints, ComplaintStatus.VERIFIED))
                .rejectedCount(countByStatus(complaints, ComplaintStatus.REJECTED))
                .actionTakenCount(countByStatus(complaints, ComplaintStatus.ACTION_TAKEN))
                .closedCount(countByStatus(complaints, ComplaintStatus.CLOSED))
                .build();
    }

    private long countByStatus(List<Complaint> complaints, ComplaintStatus status) {
        return complaints.stream().filter(complaint -> complaint.getStatus() == status).count();
    }

    private User getUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private void ensureTeacherAccess(User user, Teacher teacher) {
        ensureCollegeAccess(user, teacher.getCollege());
    }

    private void ensureCollegeAccess(User user, College college) {
        switch (user.getRole()) {
            case SUPER_ADMIN -> {
                return;
            }
            case STATE_ADMIN -> {
                if (user.getState() != null && user.getState().getId().equals(college.getUniversity().getState().getId())) {
                    return;
                }
            }
            case STATE_REVIEW_TEAM, REVIEW_SUPERVISOR -> {
                if (user.getState() != null && user.getState().getId().equals(college.getUniversity().getState().getId())) {
                    return;
                }
            }
            case UNIVERSITY_ADMIN -> {
                if (user.getUniversity() != null && user.getUniversity().getId().equals(college.getUniversity().getId())) {
                    return;
                }
            }
            case COLLEGE_ADMIN -> {
                if (user.getCollege() != null && user.getCollege().getId().equals(college.getId())) {
                    return;
                }
            }
            default -> {
            }
        }

        throw new AccessDeniedException("You are not allowed to access this report.");
    }
}
