package com.example.backend.deployment.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/healthcheck")
public class HealthCheckController {

    @Value("${server.port:8080}")
    private String port;

    @GetMapping
    public String ping() {
        return port;
    }
}
