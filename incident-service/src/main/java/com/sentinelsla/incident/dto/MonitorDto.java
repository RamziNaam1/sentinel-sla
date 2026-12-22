package com.sentinelsla.incident.dto;

import java.time.Instant;

/**
 * DTO miroir renvoyé par monitor-service (GET /api/monitors/{id}) via OpenFeign.
 */
public record MonitorDto(
        Long id,
        String ownerEmail,
        String name,
        String targetUrl,
        String httpMethod,
        int intervalSeconds,
        String status,
        SlaPolicyDto slaPolicy,
        Instant createdAt
) {
}
