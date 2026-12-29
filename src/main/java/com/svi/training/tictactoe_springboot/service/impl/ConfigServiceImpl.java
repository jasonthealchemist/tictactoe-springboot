package com.svi.training.tictactoe_springboot.service.impl;

import com.svi.training.tictactoe_springboot.dto.response.ConfigResponse;
import com.svi.training.tictactoe_springboot.service.ConfigService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.nio.file.Path;

@Service
public class ConfigServiceImpl implements ConfigService {

    private final ConfigResponse config;

    public ConfigServiceImpl(@Value("${tictactoe.data-dir}") String dataDirectory, ApplicationContext context) {
        String path = Path.of(dataDirectory).toAbsolutePath().normalize().toString();
        this.config = new ConfigResponse(path, Long.toString(context.getStartupDate()));
    }

    @Override
    public ConfigResponse getConfig() {
        return config;
    }
}
