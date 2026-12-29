package com.svi.training.tictactoe_springboot.dto.request.room;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RoomRequest(
        @NotBlank @Pattern(regexp = "[0-9a-fA-F-]{36}") String playerid) {}
