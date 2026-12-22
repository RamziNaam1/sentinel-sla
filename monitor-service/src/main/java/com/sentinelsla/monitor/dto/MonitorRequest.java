package com.sentinelsla.monitor.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record MonitorRequest(
        @NotBlank(message = "Le nom du service est obligatoire")
        String name,

        @NotBlank(message = "L'URL cible est obligatoire")
        @Pattern(regexp = "^https?://.+", message = "L'URL doit commencer par http:// ou https://")
        String targetUrl,

        @Pattern(regexp = "^(GET|HEAD|POST)$", message = "Méthode HTTP autorisée : GET, HEAD ou POST")
        String httpMethod,

        @Min(value = 10, message = "L'intervalle doit être >= 10 secondes")
        Integer intervalSeconds,

        @NotNull(message = "slaPolicyId est obligatoire")
        Long slaPolicyId
) {
}
