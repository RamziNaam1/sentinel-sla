package com.sentinelsla.notification.dto;

import java.time.Instant;

/**
 * Contrat JSON consommé depuis RabbitMQ (indépendant du package Java du producteur).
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
