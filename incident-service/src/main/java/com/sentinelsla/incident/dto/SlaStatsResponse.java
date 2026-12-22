package com.sentinelsla.incident.dto;

/**
 * Statistiques SLA calculées pour un service surveillé (prêtes pour le futur dashboard web).
 */
public record SlaStatsResponse(
        Long monitoredServiceId,
        String serviceName,
        long totalChecks,
        long successfulChecks,
        double uptimePercent,
        double averageLatencyMs,
        double requiredMinUptimePercent,
        int maxAllowedLatencyMs,
        boolean slaCompliant,
        long openIncidents
) {
}
