package com.svi.training.tictactoe_springboot.dto.response.room;

import com.svi.training.tictactoe_springboot.dto.response.game.GameMoveResponse;

import java.util.List;

public record RoomStateResponse(RoomResponse room, List<GameMoveResponse> moves) {}
