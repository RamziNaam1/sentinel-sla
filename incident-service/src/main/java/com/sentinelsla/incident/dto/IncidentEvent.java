package com.sentinelsla.incident.dto;

import java.time.Instant;

/**
 * Contrat d'événement JSON publié en asynchrone sur RabbitMQ vers notification-service.
 */
public record IncidentEvent(
        String eventId,
        String eventType,
        Long incidentId,
        Long monitoredServiceId,
        String serviceName,
        String severity,
        String recipientEmail,
        String summary,
        Instant occurredAt
) {
}
