package com.svi.training.tictactoe_springboot.dto.request.game;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SaveMoveRequest(
        @NotBlank @Pattern(regexp = "[0-9a-fA-F-]{36}") String gameid,
        @NotBlank @Pattern(regexp = "[0-9a-fA-F-]{36}") String playerid,
        @NotBlank @Size(max = 50) String playerName,
        @Pattern(regexp = "[XO]") String symbol,
        @Min(0) @Max(8) int location,
        @NotBlank @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}") String datesave) {}
