package com.sentinelsla.incident.dto;

import java.time.Instant;

public record HealthCheckResponse(
        Long id,
        Long monitoredServiceId,
        Integer httpStatus,
        long responseTimeMs,
        boolean healthy,
        boolean slaLatencyViolated,
        String errorMessage,
        Instant checkedAt
) {
}
