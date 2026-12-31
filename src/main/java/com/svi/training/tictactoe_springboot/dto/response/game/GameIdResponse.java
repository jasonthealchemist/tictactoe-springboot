package com.svi.training.tictactoe_springboot.dto.response.game;

import java.util.List;

public record GameIdResponse(
        String gameid,
        List<PlayerOptionResponse> players,
        String playerX,
        String playerO,
        String datestart,
        int totalMoves,
        String result,
        String roomCode) {}
