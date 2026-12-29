package com.svi.training.tictactoe_springboot.controller;

import com.svi.training.tictactoe_springboot.dto.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/health")
public class HealthController {

    @GetMapping
    public ApiResponse health() {
        return new ApiResponse("UP");
    }
}
