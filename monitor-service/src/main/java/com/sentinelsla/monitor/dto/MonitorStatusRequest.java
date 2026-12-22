package com.sentinelsla.monitor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record MonitorStatusRequest(
        @NotBlank(message = "Le statut est obligatoire")
        @Pattern(regexp = "^(ACTIVE|PAUSED)$", message = "Statut attendu : ACTIVE ou PAUSED")
        String status
) {
}
