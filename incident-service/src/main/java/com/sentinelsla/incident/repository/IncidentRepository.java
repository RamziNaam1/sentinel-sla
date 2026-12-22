package com.sentinelsla.incident.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.sentinelsla.incident.entity.Incident;
import com.sentinelsla.incident.entity.IncidentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    Optional<Incident> findFirstByMonitoredServiceIdAndStatusInOrderByOpenedAtDesc(
            Long monitoredServiceId,
            Collection<IncidentStatus> statuses
    );

    List<Incident> findByStatusOrderByOpenedAtDesc(IncidentStatus status);

    List<Incident> findAllByOrderByOpenedAtDesc();

    List<Incident> findByMonitoredServiceIdOrderByOpenedAtDesc(Long monitoredServiceId);
}
