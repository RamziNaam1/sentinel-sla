package com.sentinelsla.monitor.dto;

import java.time.Instant;

public record MonitorResponse(
        Long id,
        String ownerEmail,
        String name,
        String targetUrl,
        String httpMethod,
        int intervalSeconds,
        String status,
        SlaPolicyResponse slaPolicy,
        Instant createdAt
) {
}
