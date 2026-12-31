package com.svi.training.tictactoe_springboot.mapper;

import com.svi.training.tictactoe_springboot.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe_springboot.dto.response.game.GameIdResponse;
import com.svi.training.tictactoe_springboot.dto.response.game.GameMoveResponse;
import com.svi.training.tictactoe_springboot.dto.response.game.GameSummaryResponse;
import com.svi.training.tictactoe_springboot.dto.response.game.PlayerOptionResponse;
import com.svi.training.tictactoe_springboot.entity.GameMove;
import com.svi.training.tictactoe_springboot.enums.GameResult;
import com.svi.training.tictactoe_springboot.enums.Symbol;
import com.svi.training.tictactoe_springboot.util.GameRules;

import java.util.LinkedHashMap;
import java.util.List;

public final class GameMapper {

    private GameMapper() {}

    public static GameMove toEntity(SaveMoveRequest request, String gameId, String playerId,
                                    String playerName, String roomCode) {
        return new GameMove(
                gameId,
                playerId,
                playerName,
                request.symbol(),
                request.location(),
                request.datesave(),
                roomCode);
    }

    public static GameMoveResponse toResponse(GameMove move) {
        return new GameMoveResponse(
                move.gameid(),
                move.playerid(),
                move.playerName(),
                move.symbol(),
                move.location(),
                move.datesave());
    }

    public static GameIdResponse toGame(String id, List<GameMove> moves) {
        var players = new LinkedHashMap<String, PlayerOptionResponse>();
        for (GameMove move : moves) {
            players.putIfAbsent(move.playerid(), new PlayerOptionResponse(move.playerid(), move.playerName()));
        }
        return new GameIdResponse(id, List.copyOf(players.values()),
                nameFor(moves, Symbol.X), nameFor(moves, Symbol.O),
                startTime(moves), moves.size(), GameRules.result(moves).description(), roomCode(moves));
    }

    public static GameSummaryResponse toSummary(String id, int number, String playerId, List<GameMove> moves) {
        Symbol own = moves.stream()
                .filter(move -> move.playerid().equals(playerId))
                .map(GameMove::symbol)
                .findFirst().orElse(null);
        String opponent = own == null ? null : nameFor(moves, own.opposite());
        if (opponent == null) {
            opponent = "\u2014";
        }
        GameResult result = GameRules.result(moves);
        return new GameSummaryResponse(id, number, nameFor(moves, Symbol.X), nameFor(moves, Symbol.O),
                moves.size(), startTime(moves), opponent,
                own == null ? result.description() : result.forPlayer(own, opponent), roomCode(moves));
    }

    private static String roomCode(List<GameMove> moves) {
        return moves.stream().map(GameMove::roomCode).filter(code -> code != null && !code.isBlank())
                .findFirst().orElse(null);
    }

    private static String startTime(List<GameMove> moves) {
        return moves.isEmpty() ? null : moves.getFirst().datesave();
    }

    private static String nameFor(List<GameMove> moves, Symbol symbol) {
        return moves.stream()
                .filter(move -> move.symbol() == symbol)
                .map(GameMove::playerName)
                .findFirst().orElse(null);
    }
}
