package com.svi.training.tictactoe_springboot.entity;

public record Room(String roomid, String hostPlayerId, String guestPlayerId, String gameid,
                   String xPlayerId, String readyPlayerId, int hostWins, int guestWins, int draws) {

    public String code() {
        return roomid.substring(0, 8).toUpperCase(java.util.Locale.ROOT);
    }

    public boolean hasPlayer(String playerId) {
        return hostPlayerId.equals(playerId) || playerId.equals(guestPlayerId);
    }
}
