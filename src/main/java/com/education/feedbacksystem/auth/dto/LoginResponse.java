package com.education.feedbacksystem.auth.dto;

import com.education.feedbacksystem.common.enums.UserRole;
import com.education.feedbacksystem.common.enums.UserStatus;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class LoginResponse {

    private final String accessToken;
    private final String tokenType;
    private final UserProfile user;

    @Getter
    @Builder
    @AllArgsConstructor
    public static class UserProfile {
        private final UUID id;
        private final String fullName;
        private final String email;
        private final UserRole role;
        private final UserStatus status;
        private final boolean mustChangePassword;
        private final UUID stateId;
        private final String stateName;
        private final UUID universityId;
        private final String universityName;
        private final UUID collegeId;
        private final String collegeName;
    }
}
