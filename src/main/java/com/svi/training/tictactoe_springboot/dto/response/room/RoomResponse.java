package com.svi.training.tictactoe_springboot.dto.response.room;

import com.svi.training.tictactoe_springboot.enums.RoomStatus;

public record RoomResponse(
        String roomid,
        String hostPlayerId,
        String guestPlayerId,
        String gameid,
        RoomStatus status,
        String code,
        String xPlayerId,
        String readyPlayerId,
        int hostWins,
        int guestWins,
        int draws) {}
