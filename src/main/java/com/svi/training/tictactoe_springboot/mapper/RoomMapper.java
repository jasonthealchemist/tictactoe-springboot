package com.svi.training.tictactoe_springboot.mapper;

import com.svi.training.tictactoe_springboot.dto.response.room.RoomResponse;
import com.svi.training.tictactoe_springboot.entity.Room;
import com.svi.training.tictactoe_springboot.enums.RoomStatus;

import java.util.UUID;

public final class RoomMapper {

    private RoomMapper() {}

    public static Room create(String hostId) {
        return new Room(UUID.randomUUID().toString(), hostId, null, null);
    }

    public static Room join(Room room, String guestId) {
        return new Room(room.roomid(), room.hostPlayerId(), guestId, UUID.randomUUID().toString());
    }

    public static RoomResponse toResponse(Room room) {
        return new RoomResponse(
                room.roomid(),
                room.hostPlayerId(),
                room.guestPlayerId(),
                room.gameid(),
                room.guestPlayerId() == null ? RoomStatus.OPEN : RoomStatus.FULL);
    }
}
