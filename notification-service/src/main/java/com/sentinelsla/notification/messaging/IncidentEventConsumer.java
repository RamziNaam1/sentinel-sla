package com.sentinelsla.notification.messaging;

import java.nio.charset.StandardCharsets;

import com.sentinelsla.notification.dto.IncidentEvent;
import com.sentinelsla.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * CONSOMMATEUR RabbitMQ : écoute la file durable sentinel.notifications.queue,
 * désérialise explicitement le JSON en IncidentEvent (type sûr, sans polymorphisme)
 * puis délègue à NotificationService (email HTML + persistance BD).
 * Si le JSON est corrompu, l'exception envoie le message vers la DLQ (default-requeue-rejected=false).
 */
@Component
public class IncidentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(IncidentEventConsumer.class);

    private final NotificationService notificationService;
    private final JsonMapper jsonMapper;

    public IncidentEventConsumer(NotificationService notificationService, JsonMapper jsonMapper) {
        this.notificationService = notificationService;
        this.jsonMapper = jsonMapper;
    }

    @RabbitListener(queues = "${sentinel.messaging.notification-queue}")
    public void onIncidentEvent(Message message) {
        String rawJson = new String(message.getBody(), StandardCharsets.UTF_8);
        IncidentEvent event = jsonMapper.readValue(rawJson, IncidentEvent.class);
        log.info("Consumed RabbitMQ event [eventId={}, type={}, incidentId={}]",
                event.eventId(), event.eventType(), event.incidentId());
        notificationService.processIncidentEvent(event);
    }
}
