package com.svi.training.tictactoe_springboot.dto.response.game;

import java.util.UUID;

public record PlayerOptionResponse(UUID playerid, String playerName) {}
