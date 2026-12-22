package com.sentinelsla.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Service technique Config Server (port 8888).
 * Centralise la configuration de tous les microservices SentinelSLA en mode "native"
 * afin de garantir un démarrage autonome sans dépendance à un dépôt Git externe en démo.
 */
@SpringBootApplication
@EnableConfigServer
public class ConfigServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConfigServerApplication.class, args);
    }
}
