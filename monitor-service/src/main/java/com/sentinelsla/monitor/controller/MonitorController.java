package com.sentinelsla.monitor.controller;

import java.util.List;

import com.sentinelsla.monitor.dto.MonitorRequest;
import com.sentinelsla.monitor.dto.MonitorResponse;
import com.sentinelsla.monitor.dto.MonitorStatusRequest;
import com.sentinelsla.monitor.service.MonitorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/monitors")
@Tag(name = "Monitors", description = "Gestion des APIs et endpoints HTTP surveillés")
public class MonitorController {

    private final MonitorService monitorService;

    public MonitorController(MonitorService monitorService) {
        this.monitorService = monitorService;
    }

    @PostMapping
    @Operation(summary = "Enregistrer une nouvelle API à surveiller")
    public ResponseEntity<MonitorResponse> create(@Valid @RequestBody MonitorRequest request,
                                                  @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(monitorService.createMonitor(request, jwt.getSubject()));
    }

    @GetMapping
    @Operation(summary = "Lister toutes les APIs surveillées")
    public ResponseEntity<List<MonitorResponse>> list() {
        return ResponseEntity.ok(monitorService.listMonitors());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer le détail d'une API surveillée (utilisé aussi par OpenFeign depuis incident-service)")
    public ResponseEntity<MonitorResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(monitorService.getMonitor(id));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Mettre en pause ou réactiver une surveillance (ACTIVE / PAUSED)")
    public ResponseEntity<MonitorResponse> updateStatus(@PathVariable Long id,
                                                        @Valid @RequestBody MonitorStatusRequest request) {
        return ResponseEntity.ok(monitorService.updateStatus(id, request.status()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une API surveillée")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        monitorService.deleteMonitor(id);
        return ResponseEntity.noContent().build();
    }
}
