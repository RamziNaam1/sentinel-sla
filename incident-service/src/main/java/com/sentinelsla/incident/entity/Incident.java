package com.sentinelsla.incident.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * Entité métier Incident représentant une indisponibilité ou une violation de latence SLA.
 */
@Entity
@Table(name = "incidents")
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "monitored_service_id", nullable = false)
    private Long monitoredServiceId;

    @Column(name = "service_name", nullable = false, length = 150)
    private String serviceName;

    @Column(name = "escalation_email", nullable = false, length = 180)
    private String escalationEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IncidentSeverity severity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IncidentStatus status;

    @Column(nullable = false, length = 500)
    private String summary;

    @Column(name = "opened_at", nullable = false, updatable = false)
    private Instant openedAt;

    @Column(name = "acknowledged_at")
    private Instant acknowledgedAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    public Incident() {
    }

    public Incident(Long monitoredServiceId, String serviceName, String escalationEmail,
                    IncidentSeverity severity, IncidentStatus status, String summary) {
        this.monitoredServiceId = monitoredServiceId;
        this.serviceName = serviceName;
        this.escalationEmail = escalationEmail;
        this.severity = severity;
        this.status = status;
        this.summary = summary;
    }

    @PrePersist
    void onCreate() {
        if (this.openedAt == null) {
            this.openedAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Long getMonitoredServiceId() {
        return monitoredServiceId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getEscalationEmail() {
        return escalationEmail;
    }

    public IncidentSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(IncidentSeverity severity) {
        this.severity = severity;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public void setStatus(IncidentStatus status) {
        this.status = status;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public Instant getOpenedAt() {
        return openedAt;
    }

    public Instant getAcknowledgedAt() {
        return acknowledgedAt;
    }

    public void setAcknowledgedAt(Instant acknowledgedAt) {
        this.acknowledgedAt = acknowledgedAt;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(Instant resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
}
