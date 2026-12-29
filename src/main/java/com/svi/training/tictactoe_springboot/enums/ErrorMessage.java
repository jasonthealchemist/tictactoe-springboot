package com.svi.training.tictactoe_springboot.enums;

public enum ErrorMessage {
    INVALID_REQUEST("Record could not be saved."),
    NOT_FOUND("Record not found."),
    METHOD_NOT_ALLOWED("Method not allowed."),
    UNSUPPORTED_MEDIA_TYPE("Unsupported media type."),
    UNEXPECTED("The server ran into an unexpected exception.");

    private final String message;

    ErrorMessage(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
