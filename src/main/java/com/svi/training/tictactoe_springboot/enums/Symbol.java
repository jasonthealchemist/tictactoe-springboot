package com.svi.training.tictactoe_springboot.enums;

public enum Symbol {
    X, O;

    public Symbol opposite() {
        return this == X ? O : X;
    }
}
