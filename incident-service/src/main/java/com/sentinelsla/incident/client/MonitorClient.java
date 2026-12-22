package com.sentinelsla.incident.client;

import com.sentinelsla.incident.dto.MonitorDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Client déclaratif OpenFeign assurant la COMMUNICATION SYNCHRONE vers monitor-service.
 * Le nom "monitor-service" est résolu dynamiquement via Eureka (load-balanced).
 * Justification métier : avant d'exécuter une sonde HTTP, incident-service doit
 * vérifier que la cible existe, qu'elle est ACTIVE, et récupérer son URL + seuils SLA.
 */
@FeignClient(name = "monitor-service", configuration = FeignJwtInterceptorConfig.class)
public interface MonitorClient {

    @GetMapping("/api/monitors/{id}")
    MonitorDto getMonitorById(@PathVariable("id") Long id);
}
