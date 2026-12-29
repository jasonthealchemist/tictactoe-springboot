package com.svi.training.tictactoe_springboot.mapper;

import com.svi.training.tictactoe_springboot.dto.response.room.RoomResponse;
import com.svi.training.tictactoe_springboot.entity.Room;

public final class RoomMapper {

    private RoomMapper() {}

    public static RoomResponse toResponse(Room room) {
        return new RoomResponse(
                room.roomid(),
                room.hostPlayerId(),
                room.guestPlayerId(),
                room.gameid(),
                room.guestPlayerId() == null ? "OPEN" : "FULL");
    }
}
