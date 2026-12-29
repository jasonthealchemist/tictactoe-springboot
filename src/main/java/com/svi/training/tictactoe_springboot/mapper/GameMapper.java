package com.svi.training.tictactoe_springboot.mapper;

import com.svi.training.tictactoe_springboot.dto.response.game.GameMoveResponse;
import com.svi.training.tictactoe_springboot.dto.response.game.GameSummaryResponse;
import com.svi.training.tictactoe_springboot.entity.GameMove;
import com.svi.training.tictactoe_springboot.util.GameRules;

import java.util.List;

public final class GameMapper {

    private GameMapper() {}

    public static GameMoveResponse toResponse(GameMove move) {
        return new GameMoveResponse(
                move.gameid(),
                move.playerid(),
                move.playerName(),
                move.symbol(),
                move.location(),
                move.datesave());
    }

    public static GameSummaryResponse toSummary(String gameid, List<GameMove> moves) {
        return new GameSummaryResponse(gameid, moves.size(), GameRules.result(moves));
    }
}
