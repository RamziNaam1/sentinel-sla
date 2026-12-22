package com.sentinelsla.monitor.dto;

import java.time.Instant;

public record SlaPolicyResponse(
        Long id,
        String name,
        int maxLatencyMs,
        double minUptimePercent,
        int consecutiveFailuresBeforeAlert,
        String escalationEmail,
        Instant createdAt
) {
}
