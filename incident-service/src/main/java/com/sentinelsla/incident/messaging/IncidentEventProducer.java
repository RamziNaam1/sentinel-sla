package com.sentinelsla.incident.messaging;

import java.nio.charset.StandardCharsets;

import com.sentinelsla.incident.dto.IncidentEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * PRODUCTEUR RabbitMQ : sérialise IncidentEvent en JSON pur (sans couplage de package Java
 * et sans risque de désérialisation polymorphique) puis le publie sur le TopicExchange.
 */
@Component
public class IncidentEventProducer {

    private static final Logger log = LoggerFactory.getLogger(IncidentEventProducer.class);

    private final RabbitTemplate rabbitTemplate;
    private final JsonMapper jsonMapper;
    private final String exchangeName;
    private final String openedRoutingKey;
    private final String resolvedRoutingKey;

    public IncidentEventProducer(RabbitTemplate rabbitTemplate,
                                 JsonMapper jsonMapper,
                                 @Value("${sentinel.messaging.exchange}") String exchangeName,
                                 @Value("${sentinel.messaging.routing-key-opened}") String openedRoutingKey,
                                 @Value("${sentinel.messaging.routing-key-resolved}") String resolvedRoutingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.jsonMapper = jsonMapper;
        this.exchangeName = exchangeName;
        this.openedRoutingKey = openedRoutingKey;
        this.resolvedRoutingKey = resolvedRoutingKey;
    }

    public void publishOpened(IncidentEvent event) {
        send(event, openedRoutingKey);
    }

    public void publishResolved(IncidentEvent event) {
        send(event, resolvedRoutingKey);
    }

    private void send(IncidentEvent event, String routingKey) {
        String payload = jsonMapper.writeValueAsString(event);
        Message message = MessageBuilder
                .withBody(payload.getBytes(StandardCharsets.UTF_8))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                .setMessageId(event.eventId())
                .build();

        rabbitTemplate.send(exchangeName, routingKey, message);
        log.info("Published RabbitMQ event [type={}, incidentId={}, routingKey={}]",
                event.eventType(), event.incidentId(), routingKey);
    }
}
