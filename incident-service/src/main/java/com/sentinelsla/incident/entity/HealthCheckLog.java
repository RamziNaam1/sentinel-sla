package com.sentinelsla.incident.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * Journal d'exécution d'une sonde HTTP (statut, temps de réponse, respect latence SLA).
 * Référence logique par monitoredServiceId vers monitor-service (pas de FK inter-BD).
 */
@Entity
@Table(name = "health_check_logs")
public class HealthCheckLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "monitored_service_id", nullable = false)
    private Long monitoredServiceId;

    @Column(name = "http_status")
    private Integer httpStatus;

    @Column(name = "response_time_ms", nullable = false)
    private long responseTimeMs;

    @Column(nullable = false)
    private boolean healthy;

    @Column(name = "sla_latency_violated", nullable = false)
    private boolean slaLatencyViolated;

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    @Column(name = "checked_at", nullable = false, updatable = false)
    private Instant checkedAt;

    public HealthCheckLog() {
    }

    public HealthCheckLog(Long monitoredServiceId, Integer httpStatus, long responseTimeMs,
                          boolean healthy, boolean slaLatencyViolated, String errorMessage) {
        this.monitoredServiceId = monitoredServiceId;
        this.httpStatus = httpStatus;
        this.responseTimeMs = responseTimeMs;
        this.healthy = healthy;
        this.slaLatencyViolated = slaLatencyViolated;
        this.errorMessage = errorMessage;
    }

    @PrePersist
    void onCreate() {
        if (this.checkedAt == null) {
            this.checkedAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Long getMonitoredServiceId() {
        return monitoredServiceId;
    }

    public Integer getHttpStatus() {
        return httpStatus;
    }

    public long getResponseTimeMs() {
        return responseTimeMs;
    }

    public boolean isHealthy() {
        return healthy;
    }

    public boolean isSlaLatencyViolated() {
        return slaLatencyViolated;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public Instant getCheckedAt() {
        return checkedAt;
    }
}
