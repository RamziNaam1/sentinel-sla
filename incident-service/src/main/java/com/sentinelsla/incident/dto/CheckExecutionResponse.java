package com.sentinelsla.incident.dto;

/**
 * Résultat retourné après déclenchement d'une sonde HTTP (check + incident éventuel).
 */
public record CheckExecutionResponse(
        String serviceName,
        String targetUrl,
        HealthCheckResponse check,
        String outcome,
        IncidentResponse activeIncident
) {
}
