package com.svi.training.tictactoe_springboot.entity;

import java.util.UUID;

public record Room(UUID roomid, UUID hostPlayerId, UUID guestPlayerId, UUID gameid,
                   UUID xPlayerId, UUID readyPlayerId, int hostWins, int guestWins, int draws) {

    public String code() {
        return roomid.toString().substring(0, 8).toUpperCase(java.util.Locale.ROOT);
    }

    public boolean hasPlayer(UUID playerId) {
        return hostPlayerId.equals(playerId) || playerId.equals(guestPlayerId);
    }
}
