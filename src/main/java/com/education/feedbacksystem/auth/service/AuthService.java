package com.education.feedbacksystem.auth.service;

import com.education.feedbacksystem.auth.dto.LoginRequest;
import com.education.feedbacksystem.auth.dto.LoginResponse;
import com.education.feedbacksystem.auth.dto.MeResponse;
import com.education.feedbacksystem.auth.dto.ChangePasswordRequest;
import com.education.feedbacksystem.common.exception.BadRequestException;
import com.education.feedbacksystem.common.exception.UnauthorizedException;
import com.education.feedbacksystem.security.CustomUserDetails;
import com.education.feedbacksystem.security.JwtService;
import com.education.feedbacksystem.user.entity.User;
import com.education.feedbacksystem.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            User user = userRepository.findById(userDetails.getUserId())
                    .orElseThrow(() -> new UnauthorizedException("User account not found."));

            return LoginResponse.builder()
                    .accessToken(jwtService.generateToken(userDetails))
                    .tokenType("Bearer")
                    .user(LoginResponse.UserProfile.builder()
                            .id(user.getId())
                            .fullName(user.getFullName())
                            .email(user.getEmail())
                            .role(user.getRole())
                            .status(user.getStatus())
                            .mustChangePassword(user.isMustChangePassword())
                            .stateId(user.getState() != null ? user.getState().getId() : null)
                            .stateName(user.getState() != null ? user.getState().getName() : null)
                            .universityId(user.getUniversity() != null ? user.getUniversity().getId() : null)
                            .universityName(user.getUniversity() != null ? user.getUniversity().getName() : null)
                            .collegeId(user.getCollege() != null ? user.getCollege().getId() : null)
                            .collegeName(user.getCollege() != null ? user.getCollege().getName() : null)
                            .build())
                    .build();
        } catch (BadCredentialsException ex) {
            throw new UnauthorizedException("Invalid credentials.");
        }
    }

    @Transactional(readOnly = true)
    public MeResponse me(CustomUserDetails currentUser) {
        User user = userRepository.findById(currentUser.getUserId())
                .orElseThrow(() -> new UnauthorizedException("User account not found."));

        return MeResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .mustChangePassword(user.isMustChangePassword())
                .stateId(user.getState() != null ? user.getState().getId() : null)
                .stateName(user.getState() != null ? user.getState().getName() : null)
                .universityId(user.getUniversity() != null ? user.getUniversity().getId() : null)
                .universityName(user.getUniversity() != null ? user.getUniversity().getName() : null)
                .collegeId(user.getCollege() != null ? user.getCollege().getId() : null)
                .collegeName(user.getCollege() != null ? user.getCollege().getName() : null)
                .build();
    }

    @Transactional
    public MeResponse changePassword(CustomUserDetails currentUser, ChangePasswordRequest request) {
        User user = userRepository.findById(currentUser.getUserId())
                .orElseThrow(() -> new UnauthorizedException("User account not found."));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect.");
        }
        if (request.getCurrentPassword().equals(request.getNewPassword())) {
            throw new BadRequestException("New password must be different from the current password.");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setMustChangePassword(false);
        userRepository.save(user);
        return me(new CustomUserDetails(user));
    }
}
