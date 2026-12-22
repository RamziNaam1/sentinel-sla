package com.sentinelsla.notification.repository;

import java.util.List;

import com.sentinelsla.notification.entity.NotificationRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRecordRepository extends JpaRepository<NotificationRecord, Long> {

    boolean existsByEventId(String eventId);

    List<NotificationRecord> findAllByOrderBySentAtDesc();

    List<NotificationRecord> findByIncidentIdOrderBySentAtDesc(Long incidentId);
}
