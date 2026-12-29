package com.svi.training.tictactoe_springboot.util;

import com.svi.training.tictactoe_springboot.entity.GameMove;
import com.svi.training.tictactoe_springboot.enums.GameResult;
import com.svi.training.tictactoe_springboot.enums.Symbol;

import java.util.List;

public final class GameRules {

    private static final int[][] LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
    };

    private GameRules() {}

    public static GameResult result(List<GameMove> moves) {
        Symbol[] board = new Symbol[9];
        for (GameMove move : moves) {
            board[move.location()] = move.symbol();
        }

        for (int[] line : LINES) {
            if (board[line[0]] != null
                    && board[line[0]] == board[line[1]]
                    && board[line[1]] == board[line[2]]) {
                return GameResult.wonBy(board[line[0]]);
            }
        }

        return moves.size() == 9 ? GameResult.DRAW : GameResult.INCOMPLETE;
    }
}
