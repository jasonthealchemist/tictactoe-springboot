package com.svi.training.tictactoe_springboot.dto.request.player;

import com.svi.training.tictactoe_springboot.util.ValidationPatterns;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterPlayerRequest(
        @NotBlank @Pattern(regexp = ValidationPatterns.UUID) String playerid,
        @NotBlank @Size(max = 50) @Pattern(regexp = ValidationPatterns.PLAYER_NAME) String name) {}
