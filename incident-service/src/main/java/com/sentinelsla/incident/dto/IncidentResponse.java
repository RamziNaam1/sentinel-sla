package com.sentinelsla.incident.dto;

import java.time.Instant;

public record IncidentResponse(
        Long id,
        Long monitoredServiceId,
        String serviceName,
        String escalationEmail,
        String severity,
        String status,
        String summary,
        Instant openedAt,
        Instant acknowledgedAt,
        Instant resolvedAt
) {
}
