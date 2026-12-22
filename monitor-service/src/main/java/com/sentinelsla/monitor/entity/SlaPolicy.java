package com.sentinelsla.monitor.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * Entité métier SlaPolicy : définit les seuils de qualité de service
 * (latence maximale, disponibilité minimale, nombre d'échecs consécutifs avant alerte).
 */
@Entity
@Table(name = "sla_policies")
public class SlaPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Column(name = "max_latency_ms", nullable = false)
    private int maxLatencyMs;

    @Column(name = "min_uptime_percent", nullable = false)
    private double minUptimePercent;

    @Column(name = "consecutive_failures_before_alert", nullable = false)
    private int consecutiveFailuresBeforeAlert;

    @Column(name = "escalation_email", nullable = false, length = 180)
    private String escalationEmail;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public SlaPolicy() {
    }

    public SlaPolicy(String name, int maxLatencyMs, double minUptimePercent,
                     int consecutiveFailuresBeforeAlert, String escalationEmail) {
        this.name = name;
        this.maxLatencyMs = maxLatencyMs;
        this.minUptimePercent = minUptimePercent;
        this.consecutiveFailuresBeforeAlert = consecutiveFailuresBeforeAlert;
        this.escalationEmail = escalationEmail;
    }

    @PrePersist
    void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getMaxLatencyMs() {
        return maxLatencyMs;
    }

    public void setMaxLatencyMs(int maxLatencyMs) {
        this.maxLatencyMs = maxLatencyMs;
    }

    public double getMinUptimePercent() {
        return minUptimePercent;
    }

    public void setMinUptimePercent(double minUptimePercent) {
        this.minUptimePercent = minUptimePercent;
    }

    public int getConsecutiveFailuresBeforeAlert() {
        return consecutiveFailuresBeforeAlert;
    }

    public void setConsecutiveFailuresBeforeAlert(int consecutiveFailuresBeforeAlert) {
        this.consecutiveFailuresBeforeAlert = consecutiveFailuresBeforeAlert;
    }

    public String getEscalationEmail() {
        return escalationEmail;
    }

    public void setEscalationEmail(String escalationEmail) {
        this.escalationEmail = escalationEmail;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
