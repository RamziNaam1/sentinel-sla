-- Script optionnel pour créer les 4 bases dans phpMyAdmin (XAMPP).
-- Les URLs JDBC incluent déjà createDatabaseIfNotExist=true, mais ce script garantit
-- le bon charset utf8mb4 sur MariaDB / MySQL.

CREATE DATABASE IF NOT EXISTS sentinel_auth_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS sentinel_monitor_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS sentinel_incident_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS sentinel_notification_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
