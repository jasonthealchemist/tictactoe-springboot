package com.svi.training.tictactoe_springboot.dto.request.room;

import com.svi.training.tictactoe_springboot.util.ValidationPatterns;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RoomRequest(
        @NotBlank @Pattern(regexp = ValidationPatterns.UUID) String playerid) {}
