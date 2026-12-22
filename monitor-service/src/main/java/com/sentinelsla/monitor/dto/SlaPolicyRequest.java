package com.sentinelsla.monitor.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record SlaPolicyRequest(
        @NotBlank(message = "Le nom de la politique SLA est obligatoire")
        String name,

        @Min(value = 50, message = "La latence max doit être >= 50 ms")
        int maxLatencyMs,

        @DecimalMin(value = "50.0", message = "L'uptime minimum doit être >= 50%")
        @DecimalMax(value = "100.0", message = "L'uptime minimum doit être <= 100%")
        double minUptimePercent,

        @Min(value = 1, message = "Le seuil d'échecs consécutifs doit être >= 1")
        int consecutiveFailuresBeforeAlert,

        @NotBlank(message = "L'email d'escalade est obligatoire")
        @Email(message = "Format d'email invalide")
        String escalationEmail
) {
}
