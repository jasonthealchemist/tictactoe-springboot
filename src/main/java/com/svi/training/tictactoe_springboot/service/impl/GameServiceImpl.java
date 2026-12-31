package com.svi.training.tictactoe_springboot.service.impl;

import com.svi.training.tictactoe_springboot.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe_springboot.dto.response.ApiResponse;
import com.svi.training.tictactoe_springboot.dto.response.ListResponse;
import com.svi.training.tictactoe_springboot.dto.response.game.GameIdResponse;
import com.svi.training.tictactoe_springboot.dto.response.game.GameMoveResponse;
import com.svi.training.tictactoe_springboot.entity.GameMove;
import com.svi.training.tictactoe_springboot.entity.Player;
import com.svi.training.tictactoe_springboot.enums.ErrorMessage;
import com.svi.training.tictactoe_springboot.enums.GameResult;
import com.svi.training.tictactoe_springboot.enums.SuccessMessage;
import com.svi.training.tictactoe_springboot.enums.Symbol;
import com.svi.training.tictactoe_springboot.exception.InvalidRequestException;
import com.svi.training.tictactoe_springboot.exception.RecordNotFoundException;
import com.svi.training.tictactoe_springboot.mapper.GameMapper;
import com.svi.training.tictactoe_springboot.mapper.PlayerMapper;
import com.svi.training.tictactoe_springboot.repository.GameRepository;
import com.svi.training.tictactoe_springboot.repository.PlayerRepository;
import com.svi.training.tictactoe_springboot.repository.RoomRepository;
import com.svi.training.tictactoe_springboot.service.GameService;
import com.svi.training.tictactoe_springboot.util.GameRules;
import com.svi.training.tictactoe_springboot.util.Ids;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;

@Service
public class GameServiceImpl implements GameService {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter
            .ofPattern("uuuu-MM-dd HH:mm:ss")
            .withResolverStyle(ResolverStyle.STRICT);

    private final GameRepository games;
    private final PlayerRepository players;
    private final RoomRepository rooms;
    private final GameHistory history;
    private final SimpMessagingTemplate messaging;

    public GameServiceImpl(
            GameRepository games,
            PlayerRepository players,
            RoomRepository rooms,
            GameHistory history,
            SimpMessagingTemplate messaging) {
        this.games = games;
        this.players = players;
        this.rooms = rooms;
        this.history = history;
        this.messaging = messaging;
    }

    @Override
    public synchronized ApiResponse saveMove(SaveMoveRequest request) {
        try {
            LocalDateTime.parse(request.datesave(), FORMAT);
        } catch (DateTimeParseException e) {
            throw invalidMove();
        }

        String gameId = Ids.normalize(request.gameid());
        String playerId = Ids.normalize(request.playerid());
        if (gameId.equals(playerId) || players.findById(gameId).isPresent()
                || !players.findGameIds(gameId).isEmpty() || games.exists(playerId)) {
            throw invalidMove();
        }

        String roomCode = validateRoom(gameId, playerId, request.symbol());
        validateTurn(games.findMoves(gameId), playerId, request.symbol(), request.location());

        var profile = players.findById(playerId);
        String name = profile.map(Player::name)
                .orElseGet(() -> GameHistory.displayName(request.playerName(), request.symbol()));
        GameMove move = GameMapper.toEntity(request, gameId, playerId, name, roomCode);
        if (profile.isEmpty() && request.playerName() != null) {
            players.save(PlayerMapper.toEntity(playerId, name));
        }
        games.saveMove(move);
        players.addGameIfAbsent(playerId, gameId);
        messaging.convertAndSend("/topic/games/" + gameId, GameMapper.toResponse(move));
        return new ApiResponse(SuccessMessage.RECORD_SAVED.getMessage());
    }

    private String validateRoom(String gameId, String playerId, Symbol symbol) {
        var room = rooms.findByGameId(gameId).orElse(null);
        if (rooms.isClosed(gameId)) {
            throw invalidMove();
        }
        if (room == null) {
            return null; // Standalone games from the original web service.
        }
        if (!room.hasPlayer(playerId) || playerId.equals(room.xPlayerId()) != (symbol == Symbol.X)) {
            throw invalidMove();
        }
        return room.code();
    }

    private void validateTurn(List<GameMove> moves, String playerId, Symbol symbol, int location) {
        Symbol expected = moves.size() % 2 == 0 ? Symbol.X : Symbol.O;
        if (expected != symbol || GameRules.result(moves) != GameResult.INCOMPLETE) {
            throw invalidMove();
        }
        for (GameMove saved : moves) {
            boolean samePlayer = saved.playerid().equals(playerId);
            boolean sameSymbol = saved.symbol() == symbol;
            if (saved.location() == location || samePlayer != sameSymbol) {
                throw invalidMove();
            }
        }
    }

    private InvalidRequestException invalidMove() {
        return new InvalidRequestException(ErrorMessage.INVALID_REQUEST.getMessage());
    }

    @Override
    public ListResponse<GameMoveResponse> getGame(String id) {
        List<GameMove> moves = history.read(Ids.normalize(id));
        if (moves.isEmpty()) {
            throw new RecordNotFoundException(ErrorMessage.NOT_FOUND.getMessage());
        }
        return new ListResponse<>(moves.stream().map(GameMapper::toResponse).toList(),
                SuccessMessage.RECORDS_FOUND.getMessage());
    }

    @Override
    public ListResponse<GameIdResponse> getAllGames() {
        List<GameIdResponse> result = games.findAllGameIds().stream()
                .map(id -> GameMapper.toGame(id, history.read(id)))
                .toList();
        return new ListResponse<>(result, SuccessMessage.RECORDS_FOUND.getMessage());
    }
}
