package com.sentinelsla.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Service technique API Gateway (port 8080).
 * Point d'entrée unique de la plateforme SentinelSLA avec routage DYNAMIQUE
 * alimenté par Eureka (discovery.locator.enabled = true dans config-repo/api-gateway.yml).
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
