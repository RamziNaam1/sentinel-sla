package com.sentinelsla.monitor.repository;

import com.sentinelsla.monitor.entity.SlaPolicy;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SlaPolicyRepository extends JpaRepository<SlaPolicy, Long> {
    boolean existsByNameIgnoreCase(String name);
}
