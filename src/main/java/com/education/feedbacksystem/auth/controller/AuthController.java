package com.education.feedbacksystem.auth.controller;

import com.education.feedbacksystem.auth.dto.LoginRequest;
import com.education.feedbacksystem.auth.dto.LoginResponse;
import com.education.feedbacksystem.auth.dto.MeResponse;
import com.education.feedbacksystem.auth.dto.ChangePasswordRequest;
import com.education.feedbacksystem.auth.service.AuthService;
import com.education.feedbacksystem.common.dto.ApiResponse;
import com.education.feedbacksystem.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success("Login successful.", authService.login(request));
    }

    @PostMapping("/change-password")
    public ApiResponse<MeResponse> changePassword(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        return ApiResponse.success("Password changed successfully.", authService.changePassword(currentUser, request));
    }

    @GetMapping("/me")
    public ApiResponse<MeResponse> me(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.success("User profile fetched successfully.", authService.me(currentUser));
    }
}
