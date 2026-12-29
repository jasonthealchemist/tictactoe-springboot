package com.svi.training.tictactoe_springboot.dto.response.game;

import com.svi.training.tictactoe_springboot.enums.Symbol;

public record GameMoveResponse(
        String gameid,
        String playerid,
        String playerName,
        Symbol symbol,
        int location,
        String datesave) {}
