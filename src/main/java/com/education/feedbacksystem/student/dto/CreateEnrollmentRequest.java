package com.education.feedbacksystem.student.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateEnrollmentRequest {

    @NotNull(message = "Student id is required.")
    private UUID studentId;

    @NotNull(message = "Subject id is required.")
    private UUID subjectId;
}
