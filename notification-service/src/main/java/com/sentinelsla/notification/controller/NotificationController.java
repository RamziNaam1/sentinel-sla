package com.sentinelsla.notification.controller;

import java.util.List;

import com.sentinelsla.notification.dto.NotificationResponse;
import com.sentinelsla.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Historique des alertes email envoyées et persistées")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    @Operation(summary = "Lister les notifications envoyées (filtre optionnel : incidentId)")
    public ResponseEntity<List<NotificationResponse>> list(
            @RequestParam(required = false) Long incidentId) {
        return ResponseEntity.ok(notificationService.listNotifications(incidentId));
    }
}
