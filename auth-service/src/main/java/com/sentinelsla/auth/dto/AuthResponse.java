package com.sentinelsla.auth.dto;

/**
 * DTO de réponse retourné après signup ou signin avec le jeton JWT signé.
 */
public record AuthResponse(
        String token,
        String tokenType,
        long expiresIn,
        Long userId,
        String email,
        String fullName,
        String role
) {
}
