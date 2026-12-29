package com.mora.backend.model.dto.response;

import com.mora.backend.model.entity.Role;
import com.mora.backend.model.entity.AuthProvider;
import com.mora.backend.model.entity.PlanTier;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String email;
    private String fullName;
    private Role role;
    private AuthProvider authProvider;
    private String avatarUrl;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime emailVerifiedAt;
    private LocalDateTime updatedAt;
    private String termsAcceptedVersion;
    private LocalDateTime termsAcceptedAt;
    private String privacyAcceptedVersion;
    private LocalDateTime privacyAcceptedAt;
    private boolean legalAcceptanceRequired;
    private PlanTier planTier;
}
