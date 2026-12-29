package com.svi.training.tictactoe_springboot.service.impl;

import com.svi.training.tictactoe_springboot.dto.response.ApiResponse;
import com.svi.training.tictactoe_springboot.dto.response.ListResponse;
import com.svi.training.tictactoe_springboot.dto.response.room.RoomResponse;
import com.svi.training.tictactoe_springboot.entity.Room;
import com.svi.training.tictactoe_springboot.enums.ErrorMessage;
import com.svi.training.tictactoe_springboot.enums.SuccessMessage;
import com.svi.training.tictactoe_springboot.exception.InvalidRequestException;
import com.svi.training.tictactoe_springboot.exception.RecordNotFoundException;
import com.svi.training.tictactoe_springboot.mapper.RoomMapper;
import com.svi.training.tictactoe_springboot.repository.PlayerRepository;
import com.svi.training.tictactoe_springboot.repository.RoomRepository;
import com.svi.training.tictactoe_springboot.service.RoomService;
import com.svi.training.tictactoe_springboot.util.Ids;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class RoomServiceImpl implements RoomService {

    private final RoomRepository rooms;
    private final PlayerRepository players;
    private final SimpMessagingTemplate messaging;

    public RoomServiceImpl(RoomRepository rooms, PlayerRepository players, SimpMessagingTemplate messaging) {
        this.rooms = rooms;
        this.players = players;
        this.messaging = messaging;
    }

    @Override
    public RoomResponse create(String pid) {
        String p = Ids.normalize(pid);
        requirePlayer(p);

        Room r = new Room(UUID.randomUUID().toString(), p, null, null);
        rooms.save(r);
        RoomResponse response = dto(r);
        messaging.convertAndSend("/topic/rooms", getRooms());
        return response;
    }

    @Override
    public RoomResponse join(String id, String pid) {
        id = Ids.normalize(id);
        Room r = rooms.findById(Ids.normalize(id))
                .orElseThrow(() -> new RecordNotFoundException(ErrorMessage.NOT_FOUND.getMessage()));

        String p = Ids.normalize(pid);
        requirePlayer(p);
        if (r.guestPlayerId() != null || r.hostPlayerId().equals(p)) {
            throw new InvalidRequestException(ErrorMessage.INVALID_REQUEST.getMessage());
        }

        r = new Room(r.roomid(), r.hostPlayerId(), p, UUID.randomUUID().toString());
        rooms.save(r);
        RoomResponse response = dto(r);
        messaging.convertAndSend("/topic/rooms", getRooms());
        return response;
    }

    @Override
    public ApiResponse leave(String id, String pid) {
        id = Ids.normalize(id);
        String playerId = Ids.normalize(pid);
        Room r = rooms.findById(Ids.normalize(id))
                .orElseThrow(() -> new RecordNotFoundException(ErrorMessage.NOT_FOUND.getMessage()));

        if (!r.hostPlayerId().equalsIgnoreCase(pid) && !playerId.equalsIgnoreCase(r.guestPlayerId())) {
            throw new InvalidRequestException(ErrorMessage.INVALID_REQUEST.getMessage());
        }

        rooms.delete(Ids.normalize(id));
        messaging.convertAndSend("/topic/rooms", getRooms());
        return new ApiResponse(SuccessMessage.RECORD_SAVED.getMessage());
    }

    @Override
    public ListResponse<RoomResponse> getRooms() {
        return new ListResponse<>(
                rooms.findAll().stream().map(this::dto).toList(),
                SuccessMessage.RECORDS_FOUND.getMessage());
    }

    private void requirePlayer(String id) {
        if (players.findById(id).isEmpty()) {
            throw new RecordNotFoundException(ErrorMessage.NOT_FOUND.getMessage());
        }
    }

    private RoomResponse dto(Room r) {
        return RoomMapper.toResponse(r);
    }
}
