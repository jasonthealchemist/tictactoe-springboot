package com.svi.training.tictactoe_springboot.service.impl;

import com.svi.training.tictactoe_springboot.dto.request.room.RoomRequest;
import com.svi.training.tictactoe_springboot.dto.response.ApiResponse;
import com.svi.training.tictactoe_springboot.dto.response.ListResponse;
import com.svi.training.tictactoe_springboot.dto.response.room.RoomResponse;
import com.svi.training.tictactoe_springboot.dto.response.room.RoomStateResponse;
import com.svi.training.tictactoe_springboot.entity.GameMove;
import com.svi.training.tictactoe_springboot.entity.Room;
import com.svi.training.tictactoe_springboot.enums.ErrorMessage;
import com.svi.training.tictactoe_springboot.enums.GameResult;
import com.svi.training.tictactoe_springboot.enums.SuccessMessage;
import com.svi.training.tictactoe_springboot.exception.InvalidRequestException;
import com.svi.training.tictactoe_springboot.exception.RecordNotFoundException;
import com.svi.training.tictactoe_springboot.mapper.GameMapper;
import com.svi.training.tictactoe_springboot.mapper.RoomMapper;
import com.svi.training.tictactoe_springboot.repository.GameRepository;
import com.svi.training.tictactoe_springboot.repository.PlayerRepository;
import com.svi.training.tictactoe_springboot.repository.RoomRepository;
import com.svi.training.tictactoe_springboot.service.RoomService;
import com.svi.training.tictactoe_springboot.util.GameRules;
import com.svi.training.tictactoe_springboot.util.Ids;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomServiceImpl implements RoomService {

    private final RoomRepository rooms;
    private final PlayerRepository players;
    private final GameRepository games;
    private final SimpMessagingTemplate messaging;

    public RoomServiceImpl(RoomRepository rooms, PlayerRepository players,
                           GameRepository games, SimpMessagingTemplate messaging) {
        this.rooms = rooms;
        this.players = players;
        this.games = games;
        this.messaging = messaging;
    }

    @Override
    public synchronized RoomStateResponse getRoom(String id) {
        Room room = requireRoom(id);
        var moves = room.gameid() == null ? List.<GameMove>of()
                : games.findMoves(room.gameid());
        return new RoomStateResponse(RoomMapper.toResponse(room),
                moves.stream().map(GameMapper::toResponse).toList());
    }

    @Override
    public synchronized RoomResponse create(RoomRequest request) {
        String host = registeredPlayer(request);
        var activeCodes = rooms.findAll().stream().map(Room::code).toList();
        Room room = RoomMapper.create(host);
        while (activeCodes.contains(room.code())) {
            room = RoomMapper.create(host);
        }
        return saveAndPublish(room);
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
    public synchronized RoomResponse rematch(String id, RoomRequest request) {
        Room room = requireRoom(id);
        String playerId = Ids.normalize(request.playerid());
        if (room.gameid() == null || !room.hasPlayer(playerId)) {
            throw new InvalidRequestException(ErrorMessage.INVALID_REQUEST.getMessage());
        }
        GameResult result = GameRules.result(games.findMoves(room.gameid()));
        if (result == GameResult.INCOMPLETE) {
            throw new InvalidRequestException(ErrorMessage.INVALID_REQUEST.getMessage());
        }
        // The first player to request a rematch starts the next round as X.
        if (room.readyPlayerId() == null || playerId.equals(room.readyPlayerId())) {
            return saveAndPublish(RoomMapper.waiting(room, playerId));
        }
        String winner = switch (result) {
            case X_WON -> room.xPlayerId();
            case O_WON -> room.hostPlayerId().equals(room.xPlayerId())
                    ? room.guestPlayerId() : room.hostPlayerId();
            default -> null;
        };
        return saveAndPublish(RoomMapper.rematch(room, winner));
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
        if (id.matches("[0-9a-fA-F]{8}")) {
            return rooms.findAll().stream().filter(room -> room.code().equalsIgnoreCase(id))
                    .findFirst().orElseThrow(() -> new RecordNotFoundException(ErrorMessage.NOT_FOUND.getMessage()));
        }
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
