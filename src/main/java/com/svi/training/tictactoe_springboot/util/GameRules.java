package com.svi.training.tictactoe_springboot.util;

import com.svi.training.tictactoe_springboot.entity.GameMove;

import java.util.List;

public final class GameRules {

    private static final int[][] LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
    };

    private GameRules() {}

    public static String result(List<GameMove> moves) {
        String[] board = new String[9];
        for (GameMove move : moves) {
            board[move.location()] = move.symbol();
        }

        for (int[] line : LINES) {
            if (board[line[0]] != null
                    && board[line[0]].equals(board[line[1]])
                    && board[line[1]].equals(board[line[2]])) {
                return board[line[0]] + " WON";
            }
        }

        return moves.size() == 9 ? "DRAW" : "INCOMPLETE";
    }
}
