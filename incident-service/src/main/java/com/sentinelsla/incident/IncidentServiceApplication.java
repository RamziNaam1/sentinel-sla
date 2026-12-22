package com.sentinelsla.incident;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Microservice métier incident-service (port 8083).
 * - Exécute des sondes HTTP (RestClient) sur les APIs enregistrées dans monitor-service.
 * - Communique en SYNCHRONE avec monitor-service via OpenFeign (avec propagation JWT).
 * - Publie des événements d'incident en ASYNCHRONE sur RabbitMQ vers notification-service.
 */
@SpringBootApplication
@EnableFeignClients
public class IncidentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(IncidentServiceApplication.class, args);
    }
}
