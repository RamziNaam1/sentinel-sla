package com.sentinelsla.incident.service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import com.sentinelsla.incident.client.MonitorClient;
import com.sentinelsla.incident.dto.CheckExecutionResponse;
import com.sentinelsla.incident.dto.HealthCheckResponse;
import com.sentinelsla.incident.dto.IncidentEvent;
import com.sentinelsla.incident.dto.IncidentResponse;
import com.sentinelsla.incident.dto.MonitorDto;
import com.sentinelsla.incident.dto.SlaStatsResponse;
import com.sentinelsla.incident.entity.HealthCheckLog;
import com.sentinelsla.incident.entity.Incident;
import com.sentinelsla.incident.entity.IncidentSeverity;
import com.sentinelsla.incident.entity.IncidentStatus;
import com.sentinelsla.incident.messaging.IncidentEventProducer;
import com.sentinelsla.incident.repository.HealthCheckLogRepository;
import com.sentinelsla.incident.repository.IncidentRepository;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

/**
 * Cœur métier d'incident-service :
 * 1. Appel SYNCHRONE OpenFeign vers monitor-service pour vérifier la cible et ses seuils SLA.
 * 2. Exécution d'une sonde HTTP réelle via RestClient.
 * 3. Persistance du log de santé et gestion automatique d'ouverture/résolution d'incidents.
 * 4. Publication ASYNCHRONE d'événements RabbitMQ vers notification-service.
 */
@Service
public class IncidentService {

    private static final List<IncidentStatus> ACTIVE_STATUSES = List.of(
            IncidentStatus.OPEN,
            IncidentStatus.ACKNOWLEDGED
    );

    private final MonitorClient monitorClient;
    private final RestClient probeRestClient;
    private final HealthCheckLogRepository checkLogRepository;
    private final IncidentRepository incidentRepository;
    private final IncidentEventProducer eventProducer;

    public IncidentService(MonitorClient monitorClient,
                           RestClient probeRestClient,
                           HealthCheckLogRepository checkLogRepository,
                           IncidentRepository incidentRepository,
                           IncidentEventProducer eventProducer) {
        this.monitorClient = monitorClient;
        this.probeRestClient = probeRestClient;
        this.checkLogRepository = checkLogRepository;
        this.incidentRepository = incidentRepository;
        this.eventProducer = eventProducer;
    }

    @Transactional
    public CheckExecutionResponse runHealthCheck(Long monitoredServiceId) {
        // 1. Appel synchrone OpenFeign vers monitor-service (propagation JWT incluse)
        MonitorDto monitor = monitorClient.getMonitorById(monitoredServiceId);
        if (!"ACTIVE".equalsIgnoreCase(monitor.status())) {
            throw new IllegalStateException("La surveillance est en pause pour : " + monitor.name());
        }

        // 2. Exécution de la sonde HTTP avec mesure de latence
        ProbeResult probe = executeProbe(monitor);
        boolean latencyViolated = probe.healthy() && probe.responseTimeMs() > monitor.slaPolicy().maxLatencyMs();

        HealthCheckLog savedLog = checkLogRepository.save(new HealthCheckLog(
                monitor.id(),
                probe.httpStatus(),
                probe.responseTimeMs(),
                probe.healthy(),
                latencyViolated,
                probe.errorMessage()
        ));

        // 3. Évaluation SLA et gestion du cycle de vie de l'incident
        Optional<Incident> activeIncidentOpt = incidentRepository
                .findFirstByMonitoredServiceIdAndStatusInOrderByOpenedAtDesc(monitor.id(), ACTIVE_STATUSES);

        String outcome;
        Incident activeIncident = activeIncidentOpt.orElse(null);

        if (!probe.healthy()) {
            int consecutiveFailures = countConsecutiveFailures(monitor.id());
            if (activeIncident == null && consecutiveFailures >= monitor.slaPolicy().consecutiveFailuresBeforeAlert()) {
                String summary = String.format(
                        "Indisponibilité détectée sur %s (%s). %d échec(s) consécutif(s). Détail : %s",
                        monitor.name(),
                        monitor.targetUrl(),
                        consecutiveFailures,
                        probe.errorMessage() != null ? probe.errorMessage() : ("HTTP " + probe.httpStatus())
                );
                activeIncident = openIncident(monitor, IncidentSeverity.CRITICAL, summary);
                outcome = "INCIDENT_OPENED_CRITICAL";
            } else if (activeIncident != null) {
                outcome = "INCIDENT_STILL_OPEN";
            } else {
                outcome = "CHECK_FAILED_BELOW_THRESHOLD";
            }
        } else if (latencyViolated) {
            if (activeIncident == null) {
                String summary = String.format(
                        "Violation de latence SLA sur %s : %d ms mesurés (seuil max : %d ms).",
                        monitor.name(),
                        probe.responseTimeMs(),
                        monitor.slaPolicy().maxLatencyMs()
                );
                activeIncident = openIncident(monitor, IncidentSeverity.WARNING, summary);
                outcome = "INCIDENT_OPENED_LATENCY_SLA";
            } else {
                outcome = "INCIDENT_STILL_OPEN_LATENCY";
            }
        } else {
            if (activeIncident != null) {
                activeIncident.setStatus(IncidentStatus.RESOLVED);
                activeIncident.setResolvedAt(Instant.now());
                Incident resolved = incidentRepository.save(activeIncident);
                publishIncidentEvent("INCIDENT_RESOLVED", resolved,
                        "Le service " + monitor.name() + " est de nouveau conforme au SLA (" + probe.responseTimeMs() + " ms).");
                activeIncident = resolved;
                outcome = "INCIDENT_AUTO_RESOLVED";
            } else {
                outcome = "HEALTHY";
            }
        }

        return new CheckExecutionResponse(
                monitor.name(),
                monitor.targetUrl(),
                toCheckResponse(savedLog),
                outcome,
                activeIncident == null ? null : toIncidentResponse(activeIncident)
        );
    }

    @Transactional(readOnly = true)
    public List<IncidentResponse> listIncidents(String statusFilter) {
        List<Incident> incidents;
        if (statusFilter == null || statusFilter.isBlank()) {
            incidents = incidentRepository.findAllByOrderByOpenedAtDesc();
        } else {
            IncidentStatus status = IncidentStatus.valueOf(statusFilter.trim().toUpperCase());
            incidents = incidentRepository.findByStatusOrderByOpenedAtDesc(status);
        }
        return incidents.stream().map(this::toIncidentResponse).toList();
    }

    @Transactional(readOnly = true)
    public IncidentResponse getIncident(Long id) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Incident introuvable : " + id));
        return toIncidentResponse(incident);
    }

    @Transactional
    public IncidentResponse acknowledge(Long id) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Incident introuvable : " + id));
        if (incident.getStatus() == IncidentStatus.RESOLVED) {
            throw new IllegalStateException("Impossible d'acquitter un incident déjà résolu.");
        }
        incident.setStatus(IncidentStatus.ACKNOWLEDGED);
        incident.setAcknowledgedAt(Instant.now());
        return toIncidentResponse(incidentRepository.save(incident));
    }

    @Transactional
    public IncidentResponse resolve(Long id) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Incident introuvable : " + id));
        if (incident.getStatus() == IncidentStatus.RESOLVED) {
            return toIncidentResponse(incident);
        }
        incident.setStatus(IncidentStatus.RESOLVED);
        incident.setResolvedAt(Instant.now());
        Incident saved = incidentRepository.save(incident);
        publishIncidentEvent("INCIDENT_RESOLVED", saved,
                "Incident résolu manuellement pour le service " + saved.getServiceName() + ".");
        return toIncidentResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<HealthCheckResponse> listChecks(Long monitoredServiceId) {
        return checkLogRepository.findTop20ByMonitoredServiceIdOrderByCheckedAtDesc(monitoredServiceId)
                .stream()
                .map(this::toCheckResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SlaStatsResponse getSlaStats(Long monitoredServiceId) {
        MonitorDto monitor = monitorClient.getMonitorById(monitoredServiceId);
        List<HealthCheckLog> logs = checkLogRepository.findByMonitoredServiceIdOrderByCheckedAtDesc(monitoredServiceId);
        long total = logs.size();
        long successful = logs.stream().filter(HealthCheckLog::isHealthy).count();
        double uptime = total == 0 ? 100.0 : Math.round((successful * 10000.0) / total) / 100.0;
        double avgLatency = total == 0 ? 0.0 : Math.round(
                logs.stream().mapToLong(HealthCheckLog::getResponseTimeMs).average().orElse(0.0) * 100.0
        ) / 100.0;

        long openCount = incidentRepository.findByMonitoredServiceIdOrderByOpenedAtDesc(monitoredServiceId)
                .stream()
                .filter(i -> i.getStatus() != IncidentStatus.RESOLVED)
                .count();

        boolean compliant = uptime >= monitor.slaPolicy().minUptimePercent()
                && (total == 0 || avgLatency <= monitor.slaPolicy().maxLatencyMs());

        return new SlaStatsResponse(
                monitor.id(),
                monitor.name(),
                total,
                successful,
                uptime,
                avgLatency,
                monitor.slaPolicy().minUptimePercent(),
                monitor.slaPolicy().maxLatencyMs(),
                compliant,
                openCount
        );
    }

    private Incident openIncident(MonitorDto monitor, IncidentSeverity severity, String summary) {
        Incident incident = incidentRepository.save(new Incident(
                monitor.id(),
                monitor.name(),
                monitor.slaPolicy().escalationEmail(),
                severity,
                IncidentStatus.OPEN,
                summary
        ));
        publishIncidentEvent("INCIDENT_OPENED", incident, summary);
        return incident;
    }

    private void publishIncidentEvent(String eventType, Incident incident, String summary) {
        IncidentEvent event = new IncidentEvent(
                UUID.randomUUID().toString(),
                eventType,
                incident.getId(),
                incident.getMonitoredServiceId(),
                incident.getServiceName(),
                incident.getSeverity().name(),
                incident.getEscalationEmail(),
                summary,
                Instant.now()
        );
        if ("INCIDENT_OPENED".equals(eventType)) {
            eventProducer.publishOpened(event);
        } else {
            eventProducer.publishResolved(event);
        }
    }

    private int countConsecutiveFailures(Long monitoredServiceId) {
        List<HealthCheckLog> recent = checkLogRepository.findTop20ByMonitoredServiceIdOrderByCheckedAtDesc(monitoredServiceId);
        int count = 0;
        for (HealthCheckLog log : recent) {
            if (!log.isHealthy()) {
                count++;
            } else {
                break;
            }
        }
        return count;
    }

    private ProbeResult executeProbe(MonitorDto monitor) {
        long start = System.currentTimeMillis();
        try {
            HttpMethod method = HttpMethod.valueOf(monitor.httpMethod().toUpperCase());
            ResponseEntity<Void> response = probeRestClient.method(method)
                    .uri(monitor.targetUrl())
                    .retrieve()
                    .onStatus(status -> true, (req, res) -> {
                        // Empêche RestClient de lever une exception sur 4xx/5xx afin de lire le vrai code HTTP
                    })
                    .toBodilessEntity();
            long elapsed = System.currentTimeMillis() - start;
            int code = response.getStatusCode().value();
            boolean healthy = code >= 200 && code < 400;
            String err = healthy ? null : "Code HTTP inattendu : " + code;
            return new ProbeResult(code, elapsed, healthy, err);
        } catch (Exception ex) {
            long elapsed = System.currentTimeMillis() - start;
            return new ProbeResult(null, elapsed, false, ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    private HealthCheckResponse toCheckResponse(HealthCheckLog log) {
        return new HealthCheckResponse(
                log.getId(),
                log.getMonitoredServiceId(),
                log.getHttpStatus(),
                log.getResponseTimeMs(),
                log.isHealthy(),
                log.isSlaLatencyViolated(),
                log.getErrorMessage(),
                log.getCheckedAt()
        );
    }

    private IncidentResponse toIncidentResponse(Incident incident) {
        return new IncidentResponse(
                incident.getId(),
                incident.getMonitoredServiceId(),
                incident.getServiceName(),
                incident.getEscalationEmail(),
                incident.getSeverity().name(),
                incident.getStatus().name(),
                incident.getSummary(),
                incident.getOpenedAt(),
                incident.getAcknowledgedAt(),
                incident.getResolvedAt()
        );
    }

    private record ProbeResult(Integer httpStatus, long responseTimeMs, boolean healthy, String errorMessage) {
    }
}
