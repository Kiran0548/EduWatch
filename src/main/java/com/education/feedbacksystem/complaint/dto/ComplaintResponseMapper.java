package com.education.feedbacksystem.complaint.dto;

import com.education.feedbacksystem.complaint.entity.Complaint;
import com.education.feedbacksystem.complaint.entity.ComplaintAttachment;
import java.util.List;

public final class ComplaintResponseMapper {

    private ComplaintResponseMapper() {
    }

    public static ComplaintResponse toStudentView(Complaint complaint) {
        return toResponse(complaint, false);
    }

    public static ComplaintResponse toReviewerView(Complaint complaint) {
        return toResponse(complaint, true);
    }

    public static ComplaintAttachmentResponse toAttachmentResponse(ComplaintAttachment attachment) {
        return ComplaintAttachmentResponse.builder()
                .id(attachment.getId())
                .complaintId(attachment.getComplaint().getId())
                .fileName(attachment.getFileName())
                .fileUrl(attachment.getFileUrl())
                .uploadedAt(attachment.getCreatedAt())
                .build();
    }

    private static ComplaintResponse toResponse(Complaint complaint, boolean hideStudentIdentity) {
        List<ComplaintStatusHistoryResponse> history = complaint.getStatusHistory().stream()
                .map(status -> ComplaintStatusHistoryResponse.builder()
                        .id(status.getId())
                        .status(status.getStatus())
                        .remarks(status.getRemarks())
                        .updatedById(status.getUpdatedBy().getId())
                        .updatedByName(status.getUpdatedBy().getFullName())
                        .updatedAt(status.getCreatedAt())
                        .build())
                .toList();

        boolean anonymousToViewer = hideStudentIdentity && Boolean.TRUE.equals(complaint.getAnonymousFlag());

        return ComplaintResponse.builder()
                .id(complaint.getId())
                .studentId(anonymousToViewer ? null : complaint.getStudent().getId())
                .studentName(anonymousToViewer ? "Anonymous" : complaint.getStudent().getUser().getFullName())
                .teacherId(complaint.getTeacher().getId())
                .teacherName(complaint.getTeacher().getUser().getFullName())
                .subjectId(complaint.getSubject().getId())
                .subjectName(complaint.getSubject().getName())
                .classScheduleId(complaint.getClassSchedule() != null ? complaint.getClassSchedule().getId() : null)
                .category(complaint.getCategory())
                .complaintText(complaint.getComplaintText())
                .anonymousFlag(complaint.getAnonymousFlag())
                .incidentDate(complaint.getIncidentDate())
                .incidentTime(complaint.getIncidentTime())
                .status(complaint.getStatus())
                .createdAt(complaint.getCreatedAt())
                .updatedAt(complaint.getUpdatedAt())
                .statusHistory(history)
                .build();
    }
}
