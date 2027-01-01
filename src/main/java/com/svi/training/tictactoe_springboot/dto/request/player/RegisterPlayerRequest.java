package com.svi.training.tictactoe_springboot.dto.request.player;

import com.svi.training.tictactoe_springboot.util.ValidationPatterns;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record RegisterPlayerRequest(
        @NotNull UUID playerid,
        @NotBlank @Size(max = 50) @Pattern(regexp = ValidationPatterns.PLAYER_NAME) String name) {}
