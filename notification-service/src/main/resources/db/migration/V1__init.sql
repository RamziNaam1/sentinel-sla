-- Migration initiale Flyway pour notification-service (compatible MySQL 8+ / MariaDB XAMPP)
CREATE TABLE IF NOT EXISTS notification_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id VARCHAR(80) NOT NULL UNIQUE,
    incident_id BIGINT NOT NULL,
    service_name VARCHAR(150) NOT NULL,
    event_type VARCHAR(40) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    channel VARCHAR(20) NOT NULL DEFAULT 'EMAIL',
    recipient_email VARCHAR(180) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    body TEXT NOT NULL,
    status VARCHAR(20) NOT NULL,
    error_message VARCHAR(500) NULL,
    sent_at DATETIME(6) NOT NULL,
    INDEX idx_notif_incident (incident_id),
    INDEX idx_notif_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
