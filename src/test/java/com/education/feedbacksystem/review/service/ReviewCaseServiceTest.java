package com.education.feedbacksystem.review.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.education.feedbacksystem.common.enums.ActionType;
import com.education.feedbacksystem.common.enums.ComplaintAssignmentStatus;
import com.education.feedbacksystem.common.enums.ComplaintCategory;
import com.education.feedbacksystem.common.enums.ComplaintStatus;
import com.education.feedbacksystem.common.enums.InspectionDecision;
import com.education.feedbacksystem.common.enums.UserRole;
import com.education.feedbacksystem.common.enums.UserStatus;
import com.education.feedbacksystem.common.exception.BadRequestException;
import com.education.feedbacksystem.complaint.entity.Complaint;
import com.education.feedbacksystem.complaint.repository.ComplaintRepository;
import com.education.feedbacksystem.institution.entity.College;
import com.education.feedbacksystem.institution.entity.State;
import com.education.feedbacksystem.institution.entity.University;
import com.education.feedbacksystem.review.dto.CreateComplaintAssignmentRequest;
import com.education.feedbacksystem.review.dto.CreateInspectionReportRequest;
import com.education.feedbacksystem.review.dto.InspectionReportResponse;
import com.education.feedbacksystem.review.entity.ComplaintAssignment;
import com.education.feedbacksystem.review.repository.ComplaintAssignmentRepository;
import com.education.feedbacksystem.review.repository.InspectionReportRepository;
import com.education.feedbacksystem.security.CustomUserDetails;
import com.education.feedbacksystem.teacher.entity.Teacher;
import com.education.feedbacksystem.user.entity.User;
import com.education.feedbacksystem.user.repository.UserRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReviewCaseServiceTest {

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private ComplaintAssignmentRepository complaintAssignmentRepository;

    @Mock
    private InspectionReportRepository inspectionReportRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ReviewCaseService reviewCaseService;

    private User reviewer;
    private User supervisor;
    private Complaint complaint;
    private CustomUserDetails reviewerPrincipal;

    @BeforeEach
    void setUp() {
        State state = new State();
        state.setId(UUID.fromString("11111111-1111-1111-1111-111111111111"));
        state.setName("Sample State");

        University university = new University();
        university.setId(UUID.fromString("22222222-2222-2222-2222-222222222222"));
        university.setName("Sample University");
        university.setState(state);

        College college = new College();
        college.setId(UUID.fromString("33333333-3333-3333-3333-333333333333"));
        college.setName("Engineering College");
        college.setUniversity(university);

        User teacherUser = new User();
        teacherUser.setId(UUID.fromString("44444444-4444-4444-4444-444444444444"));
        teacherUser.setFullName("Professor Rao");
        teacherUser.setEmail("teacher@efs.local");
        teacherUser.setPasswordHash("encoded");
        teacherUser.setRole(UserRole.TEACHER);
        teacherUser.setStatus(UserStatus.ACTIVE);

        Teacher teacher = new Teacher();
        teacher.setId(UUID.fromString("55555555-5555-5555-5555-555555555555"));
        teacher.setUser(teacherUser);
        teacher.setCollege(college);

        reviewer = new User();
        reviewer.setId(UUID.fromString("66666666-6666-6666-6666-666666666666"));
        reviewer.setFullName("State Reviewer");
        reviewer.setEmail("reviewer@efs.local");
        reviewer.setPasswordHash("encoded");
        reviewer.setRole(UserRole.STATE_REVIEW_TEAM);
        reviewer.setStatus(UserStatus.ACTIVE);
        reviewer.setState(state);

        supervisor = new User();
        supervisor.setId(UUID.fromString("77777777-7777-7777-7777-777777777777"));
        supervisor.setFullName("Review Supervisor");
        supervisor.setEmail("supervisor@efs.local");
        supervisor.setPasswordHash("encoded");
        supervisor.setRole(UserRole.REVIEW_SUPERVISOR);
        supervisor.setStatus(UserStatus.ACTIVE);
        supervisor.setState(state);

        complaint = new Complaint();
        complaint.setId(UUID.fromString("88888888-8888-8888-8888-888888888888"));
        complaint.setTeacher(teacher);
        complaint.setComplaintText("Class not conducted.");
        complaint.setCategory(ComplaintCategory.CLASS_NOT_CONDUCTED);
        complaint.setIncidentDate(LocalDate.of(2026, 5, 10));
        complaint.setStatus(ComplaintStatus.SUBMITTED);

        reviewerPrincipal = new CustomUserDetails(reviewer);
    }

    @Test
    void assignComplaintShouldMoveSubmittedComplaintToUnderReview() {
        CreateComplaintAssignmentRequest request = new CreateComplaintAssignmentRequest();
        request.setComplaintId(complaint.getId());
        request.setAssignedToUserId(supervisor.getId());
        request.setNotes("Take ownership of this complaint.");

        when(userRepository.findById(reviewer.getId())).thenReturn(Optional.of(reviewer));
        when(userRepository.findById(supervisor.getId())).thenReturn(Optional.of(supervisor));
        when(complaintRepository.findById(complaint.getId())).thenReturn(Optional.of(complaint));
        when(complaintAssignmentRepository.save(any(ComplaintAssignment.class))).thenAnswer(invocation -> {
            ComplaintAssignment assignment = invocation.getArgument(0);
            assignment.setId(UUID.randomUUID());
            assignment.setCreatedAt(LocalDateTime.now());
            assignment.setUpdatedAt(LocalDateTime.now());
            return assignment;
        });

        reviewCaseService.assignComplaint(reviewerPrincipal, request);

        assertEquals(ComplaintStatus.UNDER_REVIEW, complaint.getStatus());
        verify(complaintRepository).save(complaint);
    }

    @Test
    void createInspectionReportShouldRejectVerifiedWithoutRecommendedAction() {
        CreateInspectionReportRequest request = new CreateInspectionReportRequest();
        request.setComplaintId(complaint.getId());
        request.setDecision(InspectionDecision.VERIFIED);
        request.setFindingSummary("Video confirms the teacher did not conduct the class.");

        when(userRepository.findById(reviewer.getId())).thenReturn(Optional.of(reviewer));
        when(complaintRepository.findById(complaint.getId())).thenReturn(Optional.of(complaint));

        assertThrows(BadRequestException.class, () -> reviewCaseService.createInspectionReport(reviewerPrincipal, request));
        verify(inspectionReportRepository, never()).save(any());
    }

    @Test
    void createInspectionReportShouldRequestMoreEvidenceAndCompleteLatestAssignment() {
        complaint.setStatus(ComplaintStatus.UNDER_REVIEW);

        ComplaintAssignment latestAssignment = new ComplaintAssignment();
        latestAssignment.setId(UUID.randomUUID());
        latestAssignment.setComplaint(complaint);
        latestAssignment.setAssignedBy(supervisor);
        latestAssignment.setAssignedTo(reviewer);
        latestAssignment.setStatus(ComplaintAssignmentStatus.IN_PROGRESS);
        latestAssignment.setAssignedAt(LocalDateTime.now());

        CreateInspectionReportRequest request = new CreateInspectionReportRequest();
        request.setComplaintId(complaint.getId());
        request.setDecision(InspectionDecision.MORE_EVIDENCE_REQUIRED);
        request.setFindingSummary("Current footage is inconclusive.");
        request.setInternalNotes("Need a wider time window from the same classroom camera.");

        when(userRepository.findById(reviewer.getId())).thenReturn(Optional.of(reviewer));
        when(complaintRepository.findById(complaint.getId())).thenReturn(Optional.of(complaint));
        when(inspectionReportRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(complaintAssignmentRepository.findByComplaintIdOrderByAssignedAtDesc(complaint.getId()))
                .thenReturn(List.of(latestAssignment));
        when(complaintAssignmentRepository.save(any(ComplaintAssignment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        InspectionReportResponse response = reviewCaseService.createInspectionReport(reviewerPrincipal, request);

        assertEquals(ComplaintStatus.EVIDENCE_REQUESTED, complaint.getStatus());
        assertEquals(InspectionDecision.MORE_EVIDENCE_REQUIRED, response.getDecision());
        assertEquals(ComplaintAssignmentStatus.COMPLETED, latestAssignment.getStatus());

        ArgumentCaptor<ComplaintAssignment> assignmentCaptor = ArgumentCaptor.forClass(ComplaintAssignment.class);
        verify(complaintAssignmentRepository).save(assignmentCaptor.capture());
        assertEquals(ComplaintAssignmentStatus.COMPLETED, assignmentCaptor.getValue().getStatus());
    }

    @Test
    void createInspectionReportShouldVerifyComplaintWhenRecommendedActionProvided() {
        complaint.setStatus(ComplaintStatus.UNDER_REVIEW);

        CreateInspectionReportRequest request = new CreateInspectionReportRequest();
        request.setComplaintId(complaint.getId());
        request.setDecision(InspectionDecision.VERIFIED);
        request.setRecommendedAction(ActionType.WARNING);
        request.setFindingSummary("The complaint is supported by classroom evidence.");

        when(userRepository.findById(reviewer.getId())).thenReturn(Optional.of(reviewer));
        when(complaintRepository.findById(complaint.getId())).thenReturn(Optional.of(complaint));
        when(inspectionReportRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(complaintAssignmentRepository.findByComplaintIdOrderByAssignedAtDesc(complaint.getId()))
                .thenReturn(List.of());

        InspectionReportResponse response = reviewCaseService.createInspectionReport(reviewerPrincipal, request);

        assertEquals(ComplaintStatus.VERIFIED, complaint.getStatus());
        assertEquals(ActionType.WARNING, response.getRecommendedAction());
        verify(complaintRepository).save(complaint);
    }
}
