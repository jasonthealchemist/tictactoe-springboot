package com.svi.training.tictactoe_springboot.dto.response.player;

import java.util.UUID;

public record HistoryPlayerResponse(UUID playerid, String name, String gameDate) {}
