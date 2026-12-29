package com.svi.training.tictactoe_springboot.controller;

import com.svi.training.tictactoe_springboot.dto.response.ConfigResponse;
import com.svi.training.tictactoe_springboot.service.ConfigService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ConfigController {

    private final ConfigService service;

    public ConfigController(ConfigService service) {
        this.service = service;
    }

    @GetMapping({"/v1/configs", "/api/v1/configs", "/tictactoe-ws/api/v1/configs"})
    public ConfigResponse getConfig() {
        return service.getConfig();
    }
}
