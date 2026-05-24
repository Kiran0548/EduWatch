package com.education.feedbacksystem.student.dto;

import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BulkCreateStudentsResponse {

    private int totalRows;
    private int successfulRows;
    private int failedRows;
    private List<BulkCreateStudentsRowResult> results;
}
