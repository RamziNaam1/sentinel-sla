package com.sentinelsla.monitor.repository;

import java.util.List;

import com.sentinelsla.monitor.entity.MonitorStatus;
import com.sentinelsla.monitor.entity.MonitoredService;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MonitoredServiceRepository extends JpaRepository<MonitoredService, Long> {
    List<MonitoredService> findByStatus(MonitorStatus status);
}
