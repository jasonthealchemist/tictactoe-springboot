package com.svi.training.tictactoe_springboot.service.impl;

import com.svi.training.tictactoe_springboot.dto.request.player.RegisterPlayerRequest;
import com.svi.training.tictactoe_springboot.dto.response.ApiResponse;
import com.svi.training.tictactoe_springboot.dto.response.ListResponse;
import com.svi.training.tictactoe_springboot.dto.response.game.GameSummaryResponse;
import com.svi.training.tictactoe_springboot.dto.response.player.HistoryPlayerResponse;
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
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

@Service
public class PlayerServiceImpl implements PlayerService {

    private final PlayerRepository players;
    private final GameRepository games;
    private final GameHistory history;

    public PlayerServiceImpl(PlayerRepository players, GameRepository games, GameHistory history) {
        this.history = history;
        this.players = players;
        this.games = games;
    }

    @Override
    public ApiResponse register(RegisterPlayerRequest request) {
        Player player = PlayerMapper.toEntity(request);
        if (games.exists(player.playerid())) {
            throw new InvalidRequestException(ErrorMessage.INVALID_REQUEST.getMessage());
        }
        players.save(player);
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
    public ListResponse<HistoryPlayerResponse> getHistoryPlayers() {
        List<HistoryPlayerResponse> result = new ArrayList<>();
        for (Player player : players.findAll()) {
            var ids = players.findGameIds(player.playerid());
            if (ids.isEmpty()) {
                ids = games.findUnindexedGames(player.playerid());
            }
            // Use the newest available game to distinguish profiles sharing a display name.
            for (UUID id : ids.reversed()) {
                var moves = games.findMoves(id);
                if (!moves.isEmpty()) {
                    result.add(new HistoryPlayerResponse(player.playerid(), player.name(),
                            moves.getFirst().datesave()));
                    break;
                }
            }
        }
        result.sort(Comparator.comparing(HistoryPlayerResponse::gameDate).reversed());
        return new ListResponse<>(result, SuccessMessage.RECORDS_FOUND.getMessage());
    }

    @Override
    public PageResponse<GameSummaryResponse> getLegacyGames(UUID id, String page, String size) {
        // Payara treated invalid pagination values as defaults.
        var result = getGames(id, legacyNumber(page, 1), legacyNumber(size, 0));
        if (result.metadata().total() == 0) {
            throw new RecordNotFoundException(ErrorMessage.NOT_FOUND.getMessage());
        }
        return result;
    }

    private int legacyNumber(String value, int minimum) {
        try {
            return Math.max(Integer.parseInt(value.trim()), minimum);
        } catch (NumberFormatException e) {
            return minimum;
        }
    }

    @Override
    public PageResponse<GameSummaryResponse> getGames(UUID playerId, int page, int requestedSize) {
        if (page < 1 || requestedSize < 0) {
            throw new InvalidRequestException(ErrorMessage.INVALID_REQUEST.getMessage());
        }

        var ids = new LinkedHashSet<>(games.findUnindexedGames(playerId));
        ids.addAll(players.findGameIds(playerId));
        if (ids.isEmpty() && players.findById(playerId).isEmpty()) {
            throw new RecordNotFoundException(ErrorMessage.NOT_FOUND.getMessage());
        }

        List<UUID> newestFirst = new ArrayList<>(ids).reversed();
        int total = newestFirst.size();
        int size = requestedSize == 0 ? total : requestedSize;
        int totalPages = size == 0 ? 0 : Math.ceilDiv(total, size);
        int from = (int) Math.min((long) (page - 1) * size, total);
        int to = from + Math.min(size, total - from);
        List<GameSummaryResponse> results = new ArrayList<>();
        for (int i = from; i < to; i++) {
            UUID gameId = newestFirst.get(i);
            results.add(GameMapper.toSummary(gameId, total - i, playerId, history.read(gameId)));
        }

        return new PageResponse<>(results, new MetadataResponse(page, size, total, totalPages),
                SuccessMessage.RECORDS_FOUND.getMessage());
    }
}
