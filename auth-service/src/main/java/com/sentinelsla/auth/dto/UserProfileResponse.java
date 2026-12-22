package com.sentinelsla.auth.dto;

import java.time.Instant;

/**
 * DTO exposé sur GET /api/auth/me sans jamais exposer le hash du mot de passe.
 */
public record UserProfileResponse(
        Long id,
        String email,
        String fullName,
        String role,
        boolean enabled,
        Instant createdAt
) {
}
