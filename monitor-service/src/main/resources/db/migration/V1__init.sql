-- Migration initiale Flyway pour monitor-service (compatible MySQL 8+ / MariaDB XAMPP)
CREATE TABLE IF NOT EXISTS sla_policies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    max_latency_ms INT NOT NULL,
    min_uptime_percent DOUBLE NOT NULL,
    consecutive_failures_before_alert INT NOT NULL,
    escalation_email VARCHAR(180) NOT NULL,
    created_at DATETIME(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS monitored_services (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_email VARCHAR(180) NOT NULL,
    name VARCHAR(150) NOT NULL,
    target_url VARCHAR(500) NOT NULL,
    http_method VARCHAR(10) NOT NULL DEFAULT 'GET',
    interval_seconds INT NOT NULL DEFAULT 60,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    sla_policy_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_monitored_service_sla
        FOREIGN KEY (sla_policy_id) REFERENCES sla_policies(id)
        ON DELETE RESTRICT,
    INDEX idx_monitored_services_status (status),
    INDEX idx_monitored_services_owner (owner_email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Politique SLA par défaut prête pour tester rapidement la démo
INSERT INTO sla_policies (name, max_latency_ms, min_uptime_percent, consecutive_failures_before_alert, escalation_email, created_at)
VALUES ('Gold API SLA', 800, 99.5, 1, 'oncall@sentinelsla.local', NOW(6));
