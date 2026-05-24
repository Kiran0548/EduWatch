package com.education.feedbacksystem.marksheet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpsertStudentMarksheetRequest {

    @NotNull(message = "Student id is required.")
    private UUID studentId;

    @NotNull(message = "Subject id is required.")
    private UUID subjectId;

    @NotNull(message = "Semester is required.")
    @Min(value = 1, message = "Semester must be at least 1.")
    @Max(value = 12, message = "Semester must be at most 12.")
    private Integer semester;

    @NotNull(message = "Internal marks are required.")
    @DecimalMin(value = "0.0", inclusive = true, message = "Internal marks must be non-negative.")
    private BigDecimal internalMarks;

    @NotNull(message = "External marks are required.")
    @DecimalMin(value = "0.0", inclusive = true, message = "External marks must be non-negative.")
    private BigDecimal externalMarks;

    @NotNull(message = "Practical marks are required.")
    @DecimalMin(value = "0.0", inclusive = true, message = "Practical marks must be non-negative.")
    private BigDecimal practicalMarks;

    @Size(max = 20, message = "Grade must be at most 20 characters.")
    private String grade;

    @Size(max = 500, message = "Remarks must be at most 500 characters.")
    private String remarks;
}
