package com.svi.training.tictactoe_springboot.controller;

import com.svi.training.tictactoe_springboot.dto.response.ApiResponse;
import com.svi.training.tictactoe_springboot.service.HealthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    private final HealthService service;

    public HealthController(HealthService service) {
        this.service = service;
    }

    @GetMapping({"/v1/health", "/api/v1/health", "/tictactoe-ws/api/v1/health"})
    public ApiResponse health() {
        return service.health();
    }
}
