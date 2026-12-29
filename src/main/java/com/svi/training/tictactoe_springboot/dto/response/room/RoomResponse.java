package com.svi.training.tictactoe_springboot.dto.response.room;

public record RoomResponse(
        String roomid,
        String hostPlayerId,
        String guestPlayerId,
        String gameid,
        String status) {}
