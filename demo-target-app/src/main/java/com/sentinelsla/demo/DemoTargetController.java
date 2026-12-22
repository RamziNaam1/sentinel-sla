package com.sentinelsla.demo;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo")
@Tag(name = "Demo Target", description = "Simule des états UP / SLOW / DOWN pour la démonstration SentinelSLA")
public class DemoTargetController {

    private final AtomicReference<String> mode = new AtomicReference<>("UP");
    private final AtomicInteger artificialDelayMs = new AtomicInteger(0);

    @GetMapping("/probe")
    @Operation(summary = "Endpoint sondé par incident-service")
    public ResponseEntity<Map<String, Object>> probe() throws InterruptedException {
        int delay = artificialDelayMs.get();
        if (delay > 0) {
            Thread.sleep(delay);
        }
        String current = mode.get();
        if ("DOWN".equals(current)) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                    "status", "DOWN",
                    "delayMs", delay,
                    "timestamp", Instant.now().toString()
            ));
        }
        return ResponseEntity.ok(Map.of(
                "status", current,
                "delayMs", delay,
                "timestamp", Instant.now().toString()
        ));
    }

    @PostMapping("/simulate-up")
    @Operation(summary = "Remettre l'API cible en état nominal (HTTP 200, 0 ms)")
    public Map<String, Object> simulateUp() {
        mode.set("UP");
        artificialDelayMs.set(0);
        return Map.of("mode", "UP", "delayMs", 0);
    }

    @PostMapping("/simulate-slow")
    @Operation(summary = "Simuler une lenteur pour déclencher une violation SLA latence")
    public Map<String, Object> simulateSlow(@RequestParam(defaultValue = "1500") int delayMs) {
        mode.set("SLOW");
        artificialDelayMs.set(Math.max(0, Math.min(delayMs, 3500)));
        return Map.of("mode", "SLOW", "delayMs", artificialDelayMs.get());
    }

    @PostMapping("/simulate-down")
    @Operation(summary = "Simuler une panne (HTTP 503) pour déclencher un incident CRITICAL")
    public Map<String, Object> simulateDown() {
        mode.set("DOWN");
        artificialDelayMs.set(0);
        return Map.of("mode", "DOWN", "httpStatus", 503);
    }
}
