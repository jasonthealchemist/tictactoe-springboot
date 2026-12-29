package com.svi.training.tictactoe_springboot.util;

import com.svi.training.tictactoe_springboot.enums.ErrorMessage;
import com.svi.training.tictactoe_springboot.exception.InvalidRequestException;

import java.util.UUID;
import java.util.regex.Pattern;

public final class Ids {

    private static final Pattern ID = Pattern.compile(ValidationPatterns.UUID);

    private Ids() {}

    public static boolean isValid(String value) {
        return value != null && ID.matcher(value).matches();
    }

    public static String normalize(String value) {
        if (!isValid(value)) {
            throw new InvalidRequestException(ErrorMessage.INVALID_REQUEST.getMessage());
        }
        return UUID.fromString(value).toString();
    }
}
