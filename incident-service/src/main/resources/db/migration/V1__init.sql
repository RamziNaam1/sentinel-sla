-- Migration initiale Flyway pour incident-service (compatible MySQL 8+ / MariaDB XAMPP)
CREATE TABLE IF NOT EXISTS health_check_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    monitored_service_id BIGINT NOT NULL,
    http_status INT NULL,
    response_time_ms BIGINT NOT NULL,
    healthy TINYINT(1) NOT NULL,
    sla_latency_violated TINYINT(1) NOT NULL DEFAULT 0,
    error_message VARCHAR(500) NULL,
    checked_at DATETIME(6) NOT NULL,
    INDEX idx_hcl_service_checked (monitored_service_id, checked_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS incidents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    monitored_service_id BIGINT NOT NULL,
    service_name VARCHAR(150) NOT NULL,
    escalation_email VARCHAR(180) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    summary VARCHAR(500) NOT NULL,
    opened_at DATETIME(6) NOT NULL,
    acknowledged_at DATETIME(6) NULL,
    resolved_at DATETIME(6) NULL,
    INDEX idx_incidents_service_status (monitored_service_id, status),
    INDEX idx_incidents_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
