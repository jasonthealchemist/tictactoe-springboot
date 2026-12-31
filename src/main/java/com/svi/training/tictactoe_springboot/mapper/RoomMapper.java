package com.svi.training.tictactoe_springboot.mapper;

import com.svi.training.tictactoe_springboot.dto.response.room.RoomResponse;
import com.svi.training.tictactoe_springboot.entity.Room;
import com.svi.training.tictactoe_springboot.enums.RoomStatus;

import java.util.UUID;

public final class RoomMapper {

    private RoomMapper() {}

    public static Room create(String hostId) {
        return new Room(UUID.randomUUID().toString(), hostId, null, null, hostId, null, 0, 0, 0);
    }

    public static Room join(Room room, String guestId) {
        return new Room(room.roomid(), room.hostPlayerId(), guestId, UUID.randomUUID().toString(),
                room.hostPlayerId(), null, 0, 0, 0);
    }

    public static Room waiting(Room room, String playerId) {
        return new Room(room.roomid(), room.hostPlayerId(), room.guestPlayerId(), room.gameid(),
                room.xPlayerId(), playerId, room.hostWins(), room.guestWins(), room.draws());
    }

    public static Room rematch(Room room, String winnerId) {
        return new Room(room.roomid(), room.hostPlayerId(), room.guestPlayerId(), UUID.randomUUID().toString(),
                room.readyPlayerId(), null,
                room.hostWins() + (room.hostPlayerId().equals(winnerId) ? 1 : 0),
                room.guestWins() + (room.guestPlayerId().equals(winnerId) ? 1 : 0),
                room.draws() + (winnerId == null ? 1 : 0));
    }

    public static RoomResponse toResponse(Room room) {
        return new RoomResponse(
                room.roomid(),
                room.hostPlayerId(),
                room.guestPlayerId(),
                room.gameid(),
                room.guestPlayerId() == null ? RoomStatus.OPEN : RoomStatus.FULL,
                room.code(), room.xPlayerId(), room.readyPlayerId(),
                room.hostWins(), room.guestWins(), room.draws());
    }
}
