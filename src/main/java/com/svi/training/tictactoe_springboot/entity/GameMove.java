package com.svi.training.tictactoe_springboot.entity;

import com.svi.training.tictactoe_springboot.enums.Symbol;

public record GameMove(
        String gameid,
        String playerid,
        String playerName,
        Symbol symbol,
        int location,
        String datesave,
        String roomCode) {}
