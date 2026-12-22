package com.sentinelsla.incident.repository;

import java.util.List;

import com.sentinelsla.incident.entity.HealthCheckLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HealthCheckLogRepository extends JpaRepository<HealthCheckLog, Long> {

    List<HealthCheckLog> findTop20ByMonitoredServiceIdOrderByCheckedAtDesc(Long monitoredServiceId);

    List<HealthCheckLog> findByMonitoredServiceIdOrderByCheckedAtDesc(Long monitoredServiceId);
}
