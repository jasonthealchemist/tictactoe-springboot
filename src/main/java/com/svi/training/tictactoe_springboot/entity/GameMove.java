package com.svi.training.tictactoe_springboot.entity;

import com.svi.training.tictactoe_springboot.enums.Symbol;

import java.util.UUID;

public record GameMove(
        UUID gameid,
        UUID playerid,
        String playerName,
        Symbol symbol,
        int location,
        String datesave,
        String roomCode) {}
