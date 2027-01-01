package com.svi.training.tictactoe_springboot.dto.response.game;

import java.util.List;
import java.util.UUID;

public record GameIdResponse(
        UUID gameid,
        List<PlayerOptionResponse> players,
        String playerX,
        String playerO,
        String datestart,
        int totalMoves,
        String result,
        String roomCode) {}
