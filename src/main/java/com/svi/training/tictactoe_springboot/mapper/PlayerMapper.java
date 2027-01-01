package com.svi.training.tictactoe_springboot.mapper;

import com.svi.training.tictactoe_springboot.dto.request.player.RegisterPlayerRequest;
import com.svi.training.tictactoe_springboot.dto.response.player.HistoryPlayerResponse;
import com.svi.training.tictactoe_springboot.dto.response.player.PlayerResponse;
import com.svi.training.tictactoe_springboot.entity.Player;

import java.util.UUID;

public final class PlayerMapper {

    private PlayerMapper() {}

    public static Player toEntity(RegisterPlayerRequest request) {
        return toEntity(request.playerid(), request.name());
    }

    public static Player toEntity(UUID playerId, String name) {
        return new Player(playerId, name.trim());
    }

    public static PlayerResponse toResponse(Player player) {
        return new PlayerResponse(player.playerid(), player.name());
    }

    public static HistoryPlayerResponse toHistoryResponse(Player player, String gameDate) {
        return new HistoryPlayerResponse(player.playerid(), player.name(), gameDate);
    }
}
