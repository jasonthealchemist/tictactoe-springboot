package com.svi.training.tictactoe_springboot.dto.response.game;

import java.util.UUID;

public record GameSummaryResponse(
        UUID gameid,
        int gameNumber,
        String playerX,
        String playerO,
        int totalMoves,
        String datestart,
        String opponent,
        String result,
        String roomCode) {}
