package com.svi.training.tictactoe_springboot.util;

import com.svi.training.tictactoe_springboot.enums.ErrorMessage;
import com.svi.training.tictactoe_springboot.exception.InvalidRequestException;

import java.util.UUID;

public final class Ids {

    private Ids() {}

    public static String normalize(String value) {
        try {
            return UUID.fromString(value).toString();
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new InvalidRequestException(ErrorMessage.INVALID_REQUEST.getMessage());
        }
    }
}
