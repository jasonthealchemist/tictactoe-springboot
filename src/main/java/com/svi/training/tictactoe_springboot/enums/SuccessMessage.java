package com.svi.training.tictactoe_springboot.enums;

public enum SuccessMessage {
    UP("UP"),
    PLAYER_SAVED("Player saved."),
    RECORD_SAVED("Record saved."),
    RECORDS_FOUND("Records found.");

    private final String message;

    SuccessMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
