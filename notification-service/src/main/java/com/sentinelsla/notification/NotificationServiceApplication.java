package com.sentinelsla.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microservice notification-service (port 8084).
 * CONSOMMATEUR RabbitMQ : écoute les événements d'incident, garantit l'idempotence via eventId,
 * envoie un email HTML réel (Mailpit/SMTP) ET persiste l'historique dans sentinel_notification_db.
 */
@SpringBootApplication
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
