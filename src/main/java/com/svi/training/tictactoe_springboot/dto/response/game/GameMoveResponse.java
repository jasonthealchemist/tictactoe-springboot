package com.svi.training.tictactoe_springboot.dto.response.game;

public record GameMoveResponse(
        String gameid,
        String playerid,
        String playerName,
        String symbol,
        int location,
        String datesave) {}
