package com.svi.training.tictactoe_springboot.dto.request.player;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterPlayerRequest(
        @NotBlank @Pattern(regexp = "[0-9a-fA-F-]{36}") String playerid,
        @NotBlank @Size(max = 50) String name) {}
