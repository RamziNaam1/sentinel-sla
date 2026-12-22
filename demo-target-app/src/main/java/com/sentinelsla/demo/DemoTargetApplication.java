package com.sentinelsla.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Petite API cible contrôlable (port 8090) dédiée à la démonstration devant le jury.
 * Permet de simuler en un clic un état UP, SLOW (violation SLA latence) ou DOWN (HTTP 503).
 */
@SpringBootApplication
public class DemoTargetApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoTargetApplication.class, args);
    }
}
