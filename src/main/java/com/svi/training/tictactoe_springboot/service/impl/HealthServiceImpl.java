package com.svi.training.tictactoe_springboot.service.impl;

import com.svi.training.tictactoe_springboot.dto.response.ApiResponse;
import com.svi.training.tictactoe_springboot.enums.SuccessMessage;
import com.svi.training.tictactoe_springboot.service.HealthService;
import org.springframework.stereotype.Service;

@Service
public class HealthServiceImpl implements HealthService {

    @Override
    public ApiResponse health() {
        return new ApiResponse(SuccessMessage.UP.getMessage());
    }
}
