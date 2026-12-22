package com.sentinelsla.monitor.service;

import java.util.List;
import java.util.NoSuchElementException;

import com.sentinelsla.monitor.dto.MonitorRequest;
import com.sentinelsla.monitor.dto.MonitorResponse;
import com.sentinelsla.monitor.dto.SlaPolicyRequest;
import com.sentinelsla.monitor.dto.SlaPolicyResponse;
import com.sentinelsla.monitor.entity.MonitorStatus;
import com.sentinelsla.monitor.entity.MonitoredService;
import com.sentinelsla.monitor.entity.SlaPolicy;
import com.sentinelsla.monitor.repository.MonitoredServiceRepository;
import com.sentinelsla.monitor.repository.SlaPolicyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Couche métier de monitor-service avec conversion systématique Entity <-> DTO.
 */
@Service
public class MonitorService {

    private final SlaPolicyRepository slaPolicyRepository;
    private final MonitoredServiceRepository monitoredServiceRepository;

    public MonitorService(SlaPolicyRepository slaPolicyRepository,
                          MonitoredServiceRepository monitoredServiceRepository) {
        this.slaPolicyRepository = slaPolicyRepository;
        this.monitoredServiceRepository = monitoredServiceRepository;
    }

    @Transactional
    public SlaPolicyResponse createSlaPolicy(SlaPolicyRequest request) {
        if (slaPolicyRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new IllegalArgumentException("Une politique SLA porte déjà ce nom : " + request.name());
        }
        SlaPolicy policy = new SlaPolicy(
                request.name().trim(),
                request.maxLatencyMs(),
                request.minUptimePercent(),
                request.consecutiveFailuresBeforeAlert(),
                request.escalationEmail().trim().toLowerCase()
        );
        return toSlaResponse(slaPolicyRepository.save(policy));
    }

    @Transactional(readOnly = true)
    public List<SlaPolicyResponse> listSlaPolicies() {
        return slaPolicyRepository.findAll().stream()
                .map(this::toSlaResponse)
                .toList();
    }

    @Transactional
    public MonitorResponse createMonitor(MonitorRequest request, String ownerEmail) {
        SlaPolicy policy = slaPolicyRepository.findById(request.slaPolicyId())
                .orElseThrow(() -> new NoSuchElementException("Politique SLA introuvable : " + request.slaPolicyId()));

        String method = (request.httpMethod() == null || request.httpMethod().isBlank())
                ? "GET"
                : request.httpMethod().trim().toUpperCase();
        int interval = request.intervalSeconds() == null ? 60 : request.intervalSeconds();

        MonitoredService service = new MonitoredService(
                ownerEmail,
                request.name().trim(),
                request.targetUrl().trim(),
                method,
                interval,
                policy
        );
        return toMonitorResponse(monitoredServiceRepository.save(service));
    }

    @Transactional(readOnly = true)
    public List<MonitorResponse> listMonitors() {
        return monitoredServiceRepository.findAll().stream()
                .map(this::toMonitorResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MonitorResponse getMonitor(Long id) {
        MonitoredService service = monitoredServiceRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Service surveillé introuvable : " + id));
        return toMonitorResponse(service);
    }

    @Transactional
    public MonitorResponse updateStatus(Long id, String statusValue) {
        MonitoredService service = monitoredServiceRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Service surveillé introuvable : " + id));
        service.setStatus(MonitorStatus.valueOf(statusValue.trim().toUpperCase()));
        return toMonitorResponse(monitoredServiceRepository.save(service));
    }

    @Transactional
    public void deleteMonitor(Long id) {
        if (!monitoredServiceRepository.existsById(id)) {
            throw new NoSuchElementException("Service surveillé introuvable : " + id);
        }
        monitoredServiceRepository.deleteById(id);
    }

    private SlaPolicyResponse toSlaResponse(SlaPolicy policy) {
        return new SlaPolicyResponse(
                policy.getId(),
                policy.getName(),
                policy.getMaxLatencyMs(),
                policy.getMinUptimePercent(),
                policy.getConsecutiveFailuresBeforeAlert(),
                policy.getEscalationEmail(),
                policy.getCreatedAt()
        );
    }

    private MonitorResponse toMonitorResponse(MonitoredService service) {
        return new MonitorResponse(
                service.getId(),
                service.getOwnerEmail(),
                service.getName(),
                service.getTargetUrl(),
                service.getHttpMethod(),
                service.getIntervalSeconds(),
                service.getStatus().name(),
                toSlaResponse(service.getSlaPolicy()),
                service.getCreatedAt()
        );
    }
}
