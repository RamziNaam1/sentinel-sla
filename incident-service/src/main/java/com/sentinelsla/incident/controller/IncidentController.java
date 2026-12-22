package com.sentinelsla.incident.controller;

import java.util.List;

import com.sentinelsla.incident.dto.CheckExecutionResponse;
import com.sentinelsla.incident.dto.HealthCheckResponse;
import com.sentinelsla.incident.dto.IncidentResponse;
import com.sentinelsla.incident.dto.SlaStatsResponse;
import com.sentinelsla.incident.service.IncidentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/incidents")
@Tag(name = "Incidents & Checks", description = "Exécution des sondes HTTP, gestion des incidents et statistiques SLA")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @PostMapping("/checks/{monitoredServiceId}/run")
    @Operation(summary = "Lancer immédiatement une sonde HTTP pour un service (OpenFeign + RestClient + RabbitMQ)")
    public ResponseEntity<CheckExecutionResponse> runCheck(@PathVariable Long monitoredServiceId) {
        return ResponseEntity.ok(incidentService.runHealthCheck(monitoredServiceId));
    }

    @GetMapping("/checks/{monitoredServiceId}")
    @Operation(summary = "Consulter l'historique des 20 dernières sondes d'un service")
    public ResponseEntity<List<HealthCheckResponse>> listChecks(@PathVariable Long monitoredServiceId) {
        return ResponseEntity.ok(incidentService.listChecks(monitoredServiceId));
    }

    @GetMapping("/stats/{monitoredServiceId}")
    @Operation(summary = "Calculer les indicateurs SLA (uptime %, latence moyenne, conformité)")
    public ResponseEntity<SlaStatsResponse> getStats(@PathVariable Long monitoredServiceId) {
        return ResponseEntity.ok(incidentService.getSlaStats(monitoredServiceId));
    }

    @GetMapping
    @Operation(summary = "Lister les incidents (filtre optionnel : status=OPEN|ACKNOWLEDGED|RESOLVED)")
    public ResponseEntity<List<IncidentResponse>> list(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(incidentService.listIncidents(status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un incident par son identifiant")
    public ResponseEntity<IncidentResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(incidentService.getIncident(id));
    }

    @PatchMapping("/{id}/acknowledge")
    @Operation(summary = "Acquitter un incident en cours")
    public ResponseEntity<IncidentResponse> acknowledge(@PathVariable Long id) {
        return ResponseEntity.ok(incidentService.acknowledge(id));
    }

    @PatchMapping("/{id}/resolve")
    @Operation(summary = "Résoudre manuellement un incident et notifier sur RabbitMQ")
    public ResponseEntity<IncidentResponse> resolve(@PathVariable Long id) {
        return ResponseEntity.ok(incidentService.resolve(id));
    }
}
