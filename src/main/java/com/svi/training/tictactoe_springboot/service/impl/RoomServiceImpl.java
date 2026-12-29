package com.svi.training.tictactoe_springboot.service.impl;

import com.svi.training.tictactoe_springboot.dto.request.room.RoomRequest;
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
    public synchronized RoomResponse create(RoomRequest request) {
        String host = registeredPlayer(request);
        return saveAndPublish(RoomMapper.create(host));
    }

    @Override
    public synchronized RoomResponse join(String id, RoomRequest request) {
        Room room = requireRoom(id);
        String guest = registeredPlayer(request);
        if (room.guestPlayerId() != null || room.hostPlayerId().equals(guest)) {
            throw new InvalidRequestException(ErrorMessage.INVALID_REQUEST.getMessage());
        }
        return saveAndPublish(RoomMapper.join(room, guest));
    }

    @Override
    public synchronized ApiResponse leave(String id, RoomRequest request) {
        Room room = requireRoom(id);
        String playerId = Ids.normalize(request.playerid());
        if (!room.hasPlayer(playerId)) {
            throw new InvalidRequestException(ErrorMessage.INVALID_REQUEST.getMessage());
        }
        rooms.close(room);
        messaging.convertAndSend("/topic/rooms", getRooms());
        return new ApiResponse(SuccessMessage.RECORD_SAVED.getMessage());
    }

    @Override
    public ListResponse<RoomResponse> getRooms() {
        return new ListResponse<>(
                rooms.findAll().stream().map(RoomMapper::toResponse).toList(),
                SuccessMessage.RECORDS_FOUND.getMessage());
    }

    private RoomResponse saveAndPublish(Room room) {
        rooms.save(room);
        messaging.convertAndSend("/topic/rooms", getRooms());
        return RoomMapper.toResponse(room);
    }

    private Room requireRoom(String id) {
        return rooms.findById(Ids.normalize(id))
                .orElseThrow(() -> new RecordNotFoundException(ErrorMessage.NOT_FOUND.getMessage()));
    }

    private String registeredPlayer(RoomRequest request) {
        String id = Ids.normalize(request.playerid());
        return players.findById(id)
                .orElseThrow(() -> new RecordNotFoundException(ErrorMessage.NOT_FOUND.getMessage()))
                .playerid();
    }
}
