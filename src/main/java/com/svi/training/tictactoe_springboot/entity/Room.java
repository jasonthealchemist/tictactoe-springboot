package com.svi.training.tictactoe_springboot.entity;

public record Room(String roomid, String hostPlayerId, String guestPlayerId, String gameid) {

    public boolean hasPlayer(String playerId) {
        return hostPlayerId.equals(playerId) || playerId.equals(guestPlayerId);
    }
}
