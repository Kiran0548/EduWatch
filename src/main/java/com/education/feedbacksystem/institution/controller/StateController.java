package com.education.feedbacksystem.institution.controller;

import com.education.feedbacksystem.common.dto.ApiResponse;
import com.education.feedbacksystem.institution.dto.CreateStateRequest;
import com.education.feedbacksystem.institution.dto.StateResponse;
import com.education.feedbacksystem.institution.service.InstitutionService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/states")
@RequiredArgsConstructor
public class StateController {

    private final InstitutionService institutionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'STATE_ADMIN')")
    public ApiResponse<StateResponse> createState(@Valid @RequestBody CreateStateRequest request) {
        return ApiResponse.success("State created successfully.", institutionService.createState(request));
    }

    @GetMapping
    public ApiResponse<List<StateResponse>> getStates() {
        return ApiResponse.success("States fetched successfully.", institutionService.getStates());
    }

    @GetMapping("/{stateId}")
    public ApiResponse<StateResponse> getState(@PathVariable UUID stateId) {
        return ApiResponse.success("State fetched successfully.", institutionService.getState(stateId));
    }
}
