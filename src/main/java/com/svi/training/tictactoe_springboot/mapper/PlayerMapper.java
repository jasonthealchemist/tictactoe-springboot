package com.svi.training.tictactoe_springboot.mapper;

import com.svi.training.tictactoe_springboot.dto.response.player.PlayerResponse;
import com.svi.training.tictactoe_springboot.entity.Player;

public final class PlayerMapper {

    private PlayerMapper() {}

    public static PlayerResponse toResponse(Player player) {
        return new PlayerResponse(player.playerid(), player.name());
    }
}
