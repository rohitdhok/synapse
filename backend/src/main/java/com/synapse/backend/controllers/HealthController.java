package com.synapse.backend.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HealthController {
    public record HealthStatus(String status, String application) {}

    @GetMapping("/health")
    public HealthStatus healthCheck() {
        return new HealthStatus("UP", "Synapse");
    }
}