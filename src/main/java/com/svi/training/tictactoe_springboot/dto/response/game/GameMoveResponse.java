package com.svi.training.tictactoe_springboot.dto.response.game;

import com.svi.training.tictactoe_springboot.enums.Symbol;

import java.util.UUID;

public record GameMoveResponse(
        UUID gameid,
        UUID playerid,
        String playerName,
        Symbol symbol,
        int location,
        String datesave) {}
