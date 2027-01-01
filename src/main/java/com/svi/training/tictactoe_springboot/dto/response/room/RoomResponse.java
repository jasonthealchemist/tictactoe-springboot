package com.svi.training.tictactoe_springboot.dto.response.room;

import com.svi.training.tictactoe_springboot.enums.RoomStatus;

import java.util.UUID;

public record RoomResponse(
        UUID roomid,
        UUID hostPlayerId,
        UUID guestPlayerId,
        UUID gameid,
        RoomStatus status,
        String code,
        UUID xPlayerId,
        UUID readyPlayerId,
        int hostWins,
        int guestWins,
        int draws) {}
