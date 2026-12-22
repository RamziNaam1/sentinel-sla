package com.sentinelsla.notification.dto;

import java.time.Instant;

public record NotificationResponse(
        Long id,
        String eventId,
        Long incidentId,
        String serviceName,
        String eventType,
        String severity,
        String channel,
        String recipientEmail,
        String subject,
        String body,
        String status,
        String errorMessage,
        Instant sentAt
) {
}
