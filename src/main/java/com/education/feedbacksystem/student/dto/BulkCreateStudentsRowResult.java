package com.education.feedbacksystem.student.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BulkCreateStudentsRowResult {

    private int rowNumber;
    private boolean success;
    private String message;
    private String email;
    private String rollNumber;
}
