package com.education.feedbacksystem.attendance.dto;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AttendanceUploadResponse {

    private int totalRows;
    private int successfulRows;
    private int failedRows;
    private List<AttendanceUploadRowResult> results;
}
