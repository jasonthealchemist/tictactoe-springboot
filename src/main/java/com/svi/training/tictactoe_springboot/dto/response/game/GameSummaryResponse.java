package com.svi.training.tictactoe_springboot.dto.response.game;

public record GameSummaryResponse(
        String gameid,
        int gameNumber,
        String playerX,
        String playerO,
        int totalMoves,
        String datestart,
        String opponent,
        String result,
        String roomCode) {}
