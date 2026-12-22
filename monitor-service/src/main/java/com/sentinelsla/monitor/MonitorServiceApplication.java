package com.sentinelsla.monitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microservice métier monitor-service (port 8082).
 * Gère les politiques SLA (SlaPolicy) et le catalogue des APIs surveillées (MonitoredService).
 */
@SpringBootApplication
public class MonitorServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MonitorServiceApplication.class, args);
    }
}
