package com.education.feedbacksystem.complaint.repository;

import com.education.feedbacksystem.common.enums.UserRole;
import com.education.feedbacksystem.common.enums.ComplaintCategory;
import com.education.feedbacksystem.common.enums.ComplaintStatus;
import com.education.feedbacksystem.complaint.entity.Complaint;
import com.education.feedbacksystem.user.entity.User;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class ComplaintSpecifications {

    private ComplaintSpecifications() {
    }

    public static Specification<Complaint> withFilters(
            ComplaintStatus status,
            ComplaintCategory category,
            UUID teacherId,
            UUID subjectId,
            UUID collegeId,
            LocalDate incidentDateFrom,
            LocalDate incidentDateTo
    ) {
        return Specification.allOf(
                hasStatus(status),
                hasCategory(category),
                hasTeacherId(teacherId),
                hasSubjectId(subjectId),
                hasCollegeId(collegeId),
                incidentDateOnOrAfter(incidentDateFrom),
                incidentDateOnOrBefore(incidentDateTo)
        );
    }

    public static Specification<Complaint> withinUserScope(User user) {
        if (user == null || user.getRole() == null) {
            return (root, query, cb) -> cb.disjunction();
        }

        UserRole role = user.getRole();
        return switch (role) {
            case SUPER_ADMIN -> Specification.where(null);
            case STATE_ADMIN -> (root, query, cb) -> user.getState() == null
                    ? cb.disjunction()
                    : cb.equal(root.get("teacher").get("college").get("university").get("state").get("id"), user.getState().getId());
            case STATE_REVIEW_TEAM, REVIEW_SUPERVISOR -> (root, query, cb) -> user.getState() == null
                    ? cb.disjunction()
                    : cb.equal(root.get("teacher").get("college").get("university").get("state").get("id"), user.getState().getId());
            case UNIVERSITY_ADMIN -> (root, query, cb) -> user.getUniversity() == null
                    ? cb.disjunction()
                    : cb.equal(root.get("teacher").get("college").get("university").get("id"), user.getUniversity().getId());
            case COLLEGE_ADMIN -> (root, query, cb) -> user.getCollege() == null
                    ? cb.disjunction()
                    : cb.equal(root.get("teacher").get("college").get("id"), user.getCollege().getId());
            default -> (root, query, cb) -> cb.disjunction();
        };
    }

    private static Specification<Complaint> hasStatus(ComplaintStatus status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    private static Specification<Complaint> hasCategory(ComplaintCategory category) {
        return (root, query, cb) -> category == null ? null : cb.equal(root.get("category"), category);
    }

    private static Specification<Complaint> hasTeacherId(UUID teacherId) {
        return (root, query, cb) -> teacherId == null ? null : cb.equal(root.get("teacher").get("id"), teacherId);
    }

    private static Specification<Complaint> hasSubjectId(UUID subjectId) {
        return (root, query, cb) -> subjectId == null ? null : cb.equal(root.get("subject").get("id"), subjectId);
    }

    private static Specification<Complaint> hasCollegeId(UUID collegeId) {
        return (root, query, cb) -> collegeId == null ? null : cb.equal(root.get("teacher").get("college").get("id"), collegeId);
    }

    private static Specification<Complaint> incidentDateOnOrAfter(LocalDate dateFrom) {
        return (root, query, cb) -> dateFrom == null ? null : cb.greaterThanOrEqualTo(root.get("incidentDate"), dateFrom);
    }

    private static Specification<Complaint> incidentDateOnOrBefore(LocalDate dateTo) {
        return (root, query, cb) -> dateTo == null ? null : cb.lessThanOrEqualTo(root.get("incidentDate"), dateTo);
    }
}
