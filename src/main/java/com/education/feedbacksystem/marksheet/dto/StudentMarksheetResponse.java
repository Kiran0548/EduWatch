package com.education.feedbacksystem.marksheet.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class StudentMarksheetResponse {

    private UUID id;
    private UUID studentId;
    private String studentName;
    private String rollNumber;
    private UUID subjectId;
    private String subjectName;
    private String subjectCode;
    private Integer semester;
    private BigDecimal internalMarks;
    private BigDecimal externalMarks;
    private BigDecimal practicalMarks;
    private BigDecimal totalMarks;
    private String grade;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
