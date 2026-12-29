package com.svi.training.tictactoe_springboot.mapper;

import com.svi.training.tictactoe_springboot.dto.request.player.RegisterPlayerRequest;
import com.svi.training.tictactoe_springboot.dto.response.player.PlayerResponse;
import com.svi.training.tictactoe_springboot.entity.Player;
import com.svi.training.tictactoe_springboot.util.Ids;

public final class PlayerMapper {

    private PlayerMapper() {}

    public static Player toEntity(RegisterPlayerRequest request) {
        return toEntity(Ids.normalize(request.playerid()), request.name());
    }

    public static Player toEntity(String playerId, String name) {
        return new Player(playerId, name.trim());
    }

    public static PlayerResponse toResponse(Player player) {
        return new PlayerResponse(player.playerid(), player.name());
    }
}
