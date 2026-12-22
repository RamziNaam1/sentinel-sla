package com.sentinelsla.incident.dto;

import java.time.Instant;

/**
 * DTO miroir renvoyé par monitor-service lors de l'appel synchrone OpenFeign.
 */
public record SlaPolicyDto(
        Long id,
        String name,
        int maxLatencyMs,
        double minUptimePercent,
        int consecutiveFailuresBeforeAlert,
        String escalationEmail,
        Instant createdAt
) {
}
