package com.svi.training.tictactoe_springboot.dto.request.room;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RoomRequest(@NotNull UUID playerid) {}
