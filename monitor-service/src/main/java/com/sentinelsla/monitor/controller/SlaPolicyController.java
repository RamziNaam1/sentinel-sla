package com.sentinelsla.monitor.controller;

import java.util.List;

import com.sentinelsla.monitor.dto.SlaPolicyRequest;
import com.sentinelsla.monitor.dto.SlaPolicyResponse;
import com.sentinelsla.monitor.service.MonitorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sla-policies")
@Tag(name = "SLA Policies", description = "Définition des contrats et seuils SLA")
public class SlaPolicyController {

    private final MonitorService monitorService;

    public SlaPolicyController(MonitorService monitorService) {
        this.monitorService = monitorService;
    }

    @PostMapping
    @Operation(summary = "Créer une nouvelle politique SLA")
    public ResponseEntity<SlaPolicyResponse> create(@Valid @RequestBody SlaPolicyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(monitorService.createSlaPolicy(request));
    }

    @GetMapping
    @Operation(summary = "Lister toutes les politiques SLA")
    public ResponseEntity<List<SlaPolicyResponse>> list() {
        return ResponseEntity.ok(monitorService.listSlaPolicies());
    }
}
