package com.svi.training.tictactoe_springboot.dto.request.game;

import com.svi.training.tictactoe_springboot.enums.Symbol;
import com.svi.training.tictactoe_springboot.util.ValidationPatterns;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.Default;

public record SaveMoveRequest(
        @NotBlank @Pattern(regexp = ValidationPatterns.UUID) String gameid,
        @NotBlank @Pattern(regexp = ValidationPatterns.UUID) String playerid,
        @NotBlank(groups = WithName.class) @Size(max = 50)
        @Pattern(regexp = ValidationPatterns.PLAYER_NAME) String playerName,
        @NotNull Symbol symbol,
        @NotNull @Min(0) @Max(8) Integer location,
        @NotBlank @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}") String datesave) {

    // The original Payara request did not include a player name.
    public interface WithName extends Default {}
}
