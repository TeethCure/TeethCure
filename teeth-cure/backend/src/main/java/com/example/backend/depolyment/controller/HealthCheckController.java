package com.example.backend.depolyment.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api/healthcheck")
public class HealthCheckController {

    @Value("${server.port}")
    private String port;

    @GetMapping
    public String ping() {
        return port;
    }
}
