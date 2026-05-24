package com.education.feedbacksystem.complaint.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.education.feedbacksystem.common.enums.ComplaintCategory;
import com.education.feedbacksystem.common.enums.ComplaintStatus;
import com.education.feedbacksystem.common.enums.UserRole;
import com.education.feedbacksystem.common.enums.UserStatus;
import com.education.feedbacksystem.complaint.entity.Complaint;
import com.education.feedbacksystem.complaint.entity.ComplaintStatusHistory;
import com.education.feedbacksystem.student.entity.Student;
import com.education.feedbacksystem.subject.entity.Subject;
import com.education.feedbacksystem.teacher.entity.Teacher;
import com.education.feedbacksystem.user.entity.User;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashSet;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ComplaintResponseMapperTest {

    @Test
    void reviewerViewShouldHideStudentIdentityForAnonymousComplaint() {
        Complaint complaint = buildComplaint(true);

        ComplaintResponse response = ComplaintResponseMapper.toReviewerView(complaint);

        assertNull(response.getStudentId());
        assertEquals("Anonymous", response.getStudentName());
        assertEquals("Professor Rao", response.getTeacherName());
        assertEquals(1, response.getStatusHistory().size());
    }

    @Test
    void studentViewShouldKeepStudentIdentityForAnonymousComplaint() {
        Complaint complaint = buildComplaint(true);

        ComplaintResponse response = ComplaintResponseMapper.toStudentView(complaint);

        assertEquals(UUID.fromString("77777777-7777-7777-7777-777777777771"), response.getStudentId());
        assertEquals("Riya Sharma", response.getStudentName());
        assertNotNull(response.getStatusHistory());
    }

    @Test
    void reviewerViewShouldKeepStudentIdentityForNonAnonymousComplaint() {
        Complaint complaint = buildComplaint(false);

        ComplaintResponse response = ComplaintResponseMapper.toReviewerView(complaint);

        assertEquals(UUID.fromString("77777777-7777-7777-7777-777777777771"), response.getStudentId());
        assertEquals("Riya Sharma", response.getStudentName());
    }

    private Complaint buildComplaint(boolean anonymousFlag) {
        User studentUser = new User();
        studentUser.setId(UUID.fromString("55555555-5555-5555-5555-555555555554"));
        studentUser.setFullName("Riya Sharma");
        studentUser.setEmail("student@efs.local");
        studentUser.setRole(UserRole.STUDENT);
        studentUser.setStatus(UserStatus.ACTIVE);

        Student student = new Student();
        student.setId(UUID.fromString("77777777-7777-7777-7777-777777777771"));
        student.setUser(studentUser);
        student.setSection("A");
        student.setSemester(6);
        student.setRollNumber("CSE2026001");

        User teacherUser = new User();
        teacherUser.setId(UUID.fromString("55555555-5555-5555-5555-555555555553"));
        teacherUser.setFullName("Professor Rao");
        teacherUser.setEmail("teacher@efs.local");
        teacherUser.setRole(UserRole.TEACHER);
        teacherUser.setStatus(UserStatus.ACTIVE);

        Teacher teacher = new Teacher();
        teacher.setId(UUID.fromString("66666666-6666-6666-6666-666666666661"));
        teacher.setUser(teacherUser);
        teacher.setEmployeeCode("EMP1001");

        Subject subject = new Subject();
        subject.setId(UUID.fromString("88888888-8888-8888-8888-888888888881"));
        subject.setName("Database Management Systems");
        subject.setCode("CSE-DBMS-601");
        subject.setSemester(6);

        User reviewer = new User();
        reviewer.setId(UUID.fromString("55555555-5555-5555-5555-555555555552"));
        reviewer.setFullName("State Reviewer");
        reviewer.setEmail("reviewer@efs.local");
        reviewer.setRole(UserRole.STATE_REVIEW_TEAM);
        reviewer.setStatus(UserStatus.ACTIVE);

        ComplaintStatusHistory history = new ComplaintStatusHistory();
        history.setId(UUID.fromString("aaaaaaaa-1111-1111-1111-111111111111"));
        history.setStatus(ComplaintStatus.SUBMITTED);
        history.setRemarks("Complaint submitted by student.");
        history.setUpdatedBy(reviewer);
        history.setCreatedAt(LocalDateTime.of(2026, 5, 10, 10, 15));

        Complaint complaint = new Complaint();
        complaint.setId(UUID.fromString("99999999-9999-9999-9999-999999999999"));
        complaint.setStudent(student);
        complaint.setTeacher(teacher);
        complaint.setSubject(subject);
        complaint.setCategory(ComplaintCategory.CLASS_NOT_CONDUCTED);
        complaint.setComplaintText("The scheduled class was not conducted.");
        complaint.setAnonymousFlag(anonymousFlag);
        complaint.setIncidentDate(LocalDate.of(2026, 5, 10));
        complaint.setIncidentTime(LocalTime.of(10, 0));
        complaint.setStatus(ComplaintStatus.SUBMITTED);
        complaint.setCreatedAt(LocalDateTime.of(2026, 5, 10, 10, 0));
        complaint.setUpdatedAt(LocalDateTime.of(2026, 5, 10, 10, 15));
        complaint.setStatusHistory(new LinkedHashSet<>());
        complaint.getStatusHistory().add(history);
        return complaint;
    }
}
