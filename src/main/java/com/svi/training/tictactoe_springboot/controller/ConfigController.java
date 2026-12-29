package com.svi.training.tictactoe_springboot.controller;

import com.svi.training.tictactoe_springboot.dto.response.ConfigResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
public class ConfigController {

    private final String dataPath;
    private final Instant startup = Instant.now();

    public ConfigController(@Value("${tictactoe.data-dir}") String dataPath) {
        this.dataPath = dataPath;
    }

    @GetMapping("/v1/configs")
    public ConfigResponse getConfig() {
        return new ConfigResponse(dataPath, startup.toString());
    }
}
