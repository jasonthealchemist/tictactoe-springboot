package com.svi.training.tictactoe_springboot.service.impl;

import com.svi.training.tictactoe_springboot.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe_springboot.dto.response.ApiResponse;
import com.svi.training.tictactoe_springboot.dto.response.ListResponse;
import com.svi.training.tictactoe_springboot.dto.response.game.GameMoveResponse;
import com.svi.training.tictactoe_springboot.dto.response.game.GameSummaryResponse;
import com.svi.training.tictactoe_springboot.entity.GameMove;
import com.svi.training.tictactoe_springboot.entity.Player;
import com.svi.training.tictactoe_springboot.enums.ErrorMessage;
import com.svi.training.tictactoe_springboot.enums.SuccessMessage;
import com.svi.training.tictactoe_springboot.exception.InvalidRequestException;
import com.svi.training.tictactoe_springboot.exception.RecordNotFoundException;
import com.svi.training.tictactoe_springboot.mapper.GameMapper;
import com.svi.training.tictactoe_springboot.repository.GameRepository;
import com.svi.training.tictactoe_springboot.repository.PlayerRepository;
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

    private final GameRepository games;
    private final PlayerRepository players;
    private final SimpMessagingTemplate messaging;

    private static final DateTimeFormatter FORMAT = DateTimeFormatter
            .ofPattern("uuuu-MM-dd HH:mm:ss")
            .withResolverStyle(ResolverStyle.STRICT);

    public GameServiceImpl(GameRepository games, PlayerRepository players, SimpMessagingTemplate messaging) {
        this.games = games;
        this.players = players;
        this.messaging = messaging;
    }

    @Override
    public synchronized ApiResponse saveMove(SaveMoveRequest request) {
        String gameId = Ids.normalize(request.gameid());
        String playerId = Ids.normalize(request.playerid());

        try {
            LocalDateTime.parse(request.datesave(), FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidRequestException(ErrorMessage.INVALID_REQUEST.getMessage());
        }

        if (gameId.equals(playerId)
                || players.findById(gameId).isPresent()
                || games.findAllGameIds().contains(playerId)) {
            throw new InvalidRequestException(ErrorMessage.INVALID_REQUEST.getMessage());
        }

        List<GameMove> oldMoves = games.findMoves(gameId);
        if (!oldMoves.isEmpty()) {
            if (!GameRules.result(oldMoves).equals("INCOMPLETE")
                    || oldMoves.stream().anyMatch(move -> move.location() == request.location())) {
                throw new InvalidRequestException(ErrorMessage.INVALID_REQUEST.getMessage());
            }

            String expectedSymbol = oldMoves.size() % 2 == 0 ? "X" : "O";
            if (!expectedSymbol.equals(request.symbol()) || oldMoves.getLast().playerid().equals(playerId)) {
                throw new InvalidRequestException(ErrorMessage.INVALID_REQUEST.getMessage());
            }
        } else if (!"X".equals(request.symbol())) {
            throw new InvalidRequestException(ErrorMessage.INVALID_REQUEST.getMessage());
        }

        GameMove move = new GameMove(
                gameId,
                playerId,
                request.playerName().trim(),
                request.symbol(),
                request.location(),
                request.datesave());
        games.saveMove(move);
        if (players.findById(playerId).isEmpty()) {
            players.save(new Player(playerId, move.playerName()));
        }

        messaging.convertAndSend("/topic/games/" + gameId,
                new GameMoveResponse(
                        gameId,
                        playerId,
                        move.playerName(),
                        move.symbol(),
                        move.location(),
                        move.datesave()));
        return new ApiResponse(SuccessMessage.RECORD_SAVED.getMessage());
    }

    @Override
    public ListResponse<GameMoveResponse> getGame(String id) {
        String gameId = Ids.normalize(id);
        List<GameMove> moves = games.findMoves(gameId);
        if (moves.isEmpty()) {
            throw new RecordNotFoundException(ErrorMessage.NOT_FOUND.getMessage());
        }

        List<GameMoveResponse> result = moves.stream().map(GameMapper::toResponse).toList();
        return new ListResponse<>(result, SuccessMessage.RECORDS_FOUND.getMessage());
    }

    @Override
    public ListResponse<GameSummaryResponse> getAllGames() {
        List<GameSummaryResponse> result = games.findAllGameIds().stream()
                .map(gameId -> {
                    List<GameMove> moves = games.findMoves(gameId);
                    return GameMapper.toSummary(gameId, moves);
                })
                .toList();
        return new ListResponse<>(result, SuccessMessage.RECORDS_FOUND.getMessage());
    }
}
