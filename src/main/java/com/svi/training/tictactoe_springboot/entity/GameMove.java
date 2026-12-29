package com.svi.training.tictactoe_springboot.entity;

public record GameMove(
        String gameid,
        String playerid,
        String playerName,
        String symbol,
        int location,
        String datesave) {}
