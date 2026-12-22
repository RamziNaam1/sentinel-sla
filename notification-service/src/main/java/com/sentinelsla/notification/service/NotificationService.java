package com.sentinelsla.notification.service;

import java.util.List;

import com.sentinelsla.notification.dto.IncidentEvent;
import com.sentinelsla.notification.dto.NotificationResponse;
import com.sentinelsla.notification.entity.NotificationRecord;
import com.sentinelsla.notification.entity.NotificationStatus;
import com.sentinelsla.notification.repository.NotificationRecordRepository;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Traite chaque événement d'incident :
 * - Vérifie l'idempotence (un même eventId ne génère jamais deux emails).
 * - Envoie réellement un email HTML via JavaMailSender (Mailpit en local : localhost:8025).
 * - Enregistre la trace complète (SENT ou FAILED) dans la base MySQL notification_records.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRecordRepository repository;
    private final JavaMailSender mailSender;
    private final String fromAddress;

    public NotificationService(NotificationRecordRepository repository,
                               JavaMailSender mailSender,
                               @Value("${sentinel.mail.from:alerts@sentinelsla.local}") String fromAddress) {
        this.repository = repository;
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
    }

    @Transactional
    public void processIncidentEvent(IncidentEvent event) {
        if (repository.existsByEventId(event.eventId())) {
            log.info("Skipping duplicate RabbitMQ event [eventId={}]", event.eventId());
            return;
        }

        boolean isResolved = "INCIDENT_RESOLVED".equalsIgnoreCase(event.eventType());
        String subject = isResolved
                ? String.format("[SentinelSLA][RÉSOLU] %s (Incident #%d)", event.serviceName(), event.incidentId())
                : String.format("[SentinelSLA][%s] Alerte sur %s (Incident #%d)",
                event.severity(), event.serviceName(), event.incidentId());

        String htmlBody = buildHtmlBody(event, isResolved);

        NotificationStatus status = NotificationStatus.SENT;
        String errorMessage = null;
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(event.recipientEmail());
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(mimeMessage);
            log.info("Email notification sent [to={}, incidentId={}, eventType={}]",
                    event.recipientEmail(), event.incidentId(), event.eventType());
        } catch (Exception ex) {
            status = NotificationStatus.FAILED;
            errorMessage = ex.getClass().getSimpleName() + ": " + ex.getMessage();
            log.error("Failed to send email notification [incidentId={}]: {}",
                    event.incidentId(), errorMessage);
        }

        NotificationRecord record = new NotificationRecord(
                event.eventId(),
                event.incidentId(),
                event.serviceName(),
                event.eventType(),
                event.severity(),
                event.recipientEmail(),
                subject,
                htmlBody,
                status,
                errorMessage
        );
        repository.save(record);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> listNotifications(Long incidentId) {
        List<NotificationRecord> records = incidentId == null
                ? repository.findAllByOrderBySentAtDesc()
                : repository.findByIncidentIdOrderBySentAtDesc(incidentId);
        return records.stream().map(this::toResponse).toList();
    }

    private String buildHtmlBody(IncidentEvent event, boolean isResolved) {
        String accentColor = isResolved ? "#16a34a" : ("CRITICAL".equalsIgnoreCase(event.severity()) ? "#dc2626" : "#d97706");
        String title = isResolved ? "Incident résolu" : "Alerte SLA déclenchée";
        return """
                <div style="font-family:Segoe UI,Arial,sans-serif;max-width:600px;margin:auto;border:1px solid #e5e7eb;border-radius:8px;overflow:hidden;">
                  <div style="background:%s;color:#ffffff;padding:16px 20px;">
                    <h2 style="margin:0;font-size:18px;">SentinelSLA — %s</h2>
                  </div>
                  <div style="padding:20px;color:#111827;line-height:1.5;">
                    <p><strong>Service :</strong> %s</p>
                    <p><strong>Incident # :</strong> %d</p>
                    <p><strong>Sévérité :</strong> %s</p>
                    <p><strong>Événement :</strong> %s</p>
                    <p><strong>Détails :</strong> %s</p>
                    <p style="color:#6b7280;font-size:12px;margin-top:24px;">Event ID : %s | Horodatage : %s</p>
                  </div>
                </div>
                """.formatted(
                accentColor,
                title,
                escapeHtml(event.serviceName()),
                event.incidentId(),
                escapeHtml(event.severity()),
                escapeHtml(event.eventType()),
                escapeHtml(event.summary()),
                escapeHtml(event.eventId()),
                event.occurredAt()
        );
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private NotificationResponse toResponse(NotificationRecord record) {
        return new NotificationResponse(
                record.getId(),
                record.getEventId(),
                record.getIncidentId(),
                record.getServiceName(),
                record.getEventType(),
                record.getSeverity(),
                record.getChannel(),
                record.getRecipientEmail(),
                record.getSubject(),
                record.getBody(),
                record.getStatus().name(),
                record.getErrorMessage(),
                record.getSentAt()
        );
    }
}
