package com.svi.training.tictactoe_springboot.util;

public final class ValidationPatterns {

    public static final String UUID = "[0-9a-fA-F]{8}(?:-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}";
    public static final String PLAYER_NAME = "[^,\\r\\n]+";

    private ValidationPatterns() {}
}
