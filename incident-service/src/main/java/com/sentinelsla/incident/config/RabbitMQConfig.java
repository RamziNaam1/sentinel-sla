package com.sentinelsla.incident.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Déclaration de la topologie RabbitMQ côté producteur :
 * - TopicExchange principal : sentinel.incidents.exchange
 * - Queue durable des notifications : sentinel.notifications.queue (liée par incident.*)
 * - Dead Letter Exchange / Queue (DLX/DLQ) pour isoler les messages en échec sans perte.
 */
@Configuration
public class RabbitMQConfig {

    @Value("${sentinel.messaging.exchange}")
    private String exchangeName;

    @Value("${sentinel.messaging.notification-queue}")
    private String queueName;

    @Value("${sentinel.messaging.dlx}")
    private String dlxName;

    @Value("${sentinel.messaging.dlq}")
    private String dlqName;

    @Value("${sentinel.messaging.routing-key-pattern}")
    private String routingKeyPattern;

    @Bean
    public TopicExchange incidentExchange() {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(dlxName, true, false);
    }

    @Bean
    public Queue notificationQueue() {
        return QueueBuilder.durable(queueName)
                .withArgument("x-dead-letter-exchange", dlxName)
                .withArgument("x-dead-letter-routing-key", dlqName)
                .build();
    }

    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable(dlqName).build();
    }

    @Bean
    public Binding notificationBinding(Queue notificationQueue, TopicExchange incidentExchange) {
        return BindingBuilder.bind(notificationQueue).to(incidentExchange).with(routingKeyPattern);
    }

    @Bean
    public Binding deadLetterBinding(Queue deadLetterQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange).with(dlqName);
    }
}
