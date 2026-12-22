package com.sentinelsla.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO d'entrée pour l'inscription (POST /api/auth/signup).
 * Le rôle peut être omis (USER par défaut) ou choisi (USER/ADMIN) pour faciliter les démos.
 */
public record SignupRequest(
        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Format d'email invalide")
        String email,

        @NotBlank(message = "Le nom complet est obligatoire")
        @Size(min = 2, max = 150, message = "Le nom complet doit contenir entre 2 et 150 caractères")
        String fullName,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(min = 6, max = 100, message = "Le mot de passe doit contenir au moins 6 caractères")
        String password,

        String role
) {
}
