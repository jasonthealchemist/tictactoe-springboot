package com.svi.training.tictactoe_springboot.service.impl;

import com.svi.training.tictactoe_springboot.dto.request.player.RegisterPlayerRequest;
import com.svi.training.tictactoe_springboot.dto.response.ApiResponse;
import com.svi.training.tictactoe_springboot.dto.response.ListResponse;
import com.svi.training.tictactoe_springboot.dto.response.game.GameSummaryResponse;
import com.svi.training.tictactoe_springboot.dto.response.player.MetadataResponse;
import com.svi.training.tictactoe_springboot.dto.response.player.PageResponse;
import com.svi.training.tictactoe_springboot.dto.response.player.PlayerResponse;
import com.svi.training.tictactoe_springboot.entity.Player;
import com.svi.training.tictactoe_springboot.enums.ErrorMessage;
import com.svi.training.tictactoe_springboot.enums.SuccessMessage;
import com.svi.training.tictactoe_springboot.exception.InvalidRequestException;
import com.svi.training.tictactoe_springboot.exception.RecordNotFoundException;
import com.svi.training.tictactoe_springboot.mapper.GameMapper;
import com.svi.training.tictactoe_springboot.mapper.PlayerMapper;
import com.svi.training.tictactoe_springboot.repository.GameRepository;
import com.svi.training.tictactoe_springboot.repository.PlayerRepository;
import com.svi.training.tictactoe_springboot.service.PlayerService;
import com.svi.training.tictactoe_springboot.util.Ids;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class PlayerServiceImpl implements PlayerService {

    private final PlayerRepository players;
    private final GameRepository games;

    public PlayerServiceImpl(PlayerRepository players, GameRepository games) {
        this.players = players;
        this.games = games;
    }

    @Override
    public ApiResponse register(RegisterPlayerRequest request) {
        players.save(new Player(Ids.normalize(request.playerid()), request.name().trim()));
        return new ApiResponse(SuccessMessage.PLAYER_SAVED.getMessage());
    }

    @Override
    public ListResponse<PlayerResponse> getPlayers() {
        List<PlayerResponse> result = players.findAll().stream()
                .map(PlayerMapper::toResponse)
                .toList();
        return new ListResponse<>(result, SuccessMessage.RECORDS_FOUND.getMessage());
    }

    @Override
    public PageResponse<GameSummaryResponse> getGames(String id, int page, int requestedSize) {
        String playerId = Ids.normalize(id);
        if (players.findById(playerId).isEmpty()) {
            throw new RecordNotFoundException(ErrorMessage.NOT_FOUND.getMessage());
        }
        if (page < 1 || requestedSize < 0) {
            throw new InvalidRequestException(ErrorMessage.INVALID_REQUEST.getMessage());
        }

        List<GameSummaryResponse> all = games.findAllGameIds().stream()
                .map(gameId -> {
                    var moves = games.findMoves(gameId);
                    return GameMapper.toSummary(gameId, moves);
                })
                .filter(game -> games.findMoves(game.gameid()).stream()
                        .anyMatch(move -> move.playerid().equals(playerId)))
                .sorted(Comparator.comparing((GameSummaryResponse game) ->
                        games.findMoves(game.gameid()).getLast().datesave()).reversed())
                .toList();

        int total = all.size();
        int size = requestedSize == 0 ? total : requestedSize;
        int totalPages = size == 0 ? 0 : (total + size - 1) / size;
        int from = Math.min((page - 1) * Math.max(size, 1), total);
        int to = Math.min(from + size, total);

        return new PageResponse<>(
                all.subList(from, to),
                new MetadataResponse(page, size, total, totalPages),
                SuccessMessage.RECORDS_FOUND.getMessage());
    }
}
