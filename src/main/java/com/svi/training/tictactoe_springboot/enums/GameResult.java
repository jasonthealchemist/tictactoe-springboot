package com.svi.training.tictactoe_springboot.enums;

public enum GameResult {
    INCOMPLETE, DRAW, X_WON, O_WON;

    public String description() {
        return name().replace('_', ' ');
    }

    public String forPlayer(Symbol symbol, String opponent) {
        return switch (this) {
            case DRAW, INCOMPLETE -> description();
            case X_WON, O_WON -> (this == wonBy(symbol) ? "WIN VS " : "LOST TO ") + opponent;
        };
    }

    public static GameResult wonBy(Symbol symbol) {
        return symbol == Symbol.X ? X_WON : O_WON;
    }
}
