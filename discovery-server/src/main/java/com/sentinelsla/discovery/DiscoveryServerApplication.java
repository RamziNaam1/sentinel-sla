package com.sentinelsla.discovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Service technique Discovery Server basé sur Netflix Eureka (port 8761).
 * Permet aux microservices de s'enregistrer dynamiquement et à la Gateway / OpenFeign
 * de les localiser par nom logique sans coder les ports ou adresses en dur.
 */
@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServerApplication.class, args);
    }
}
