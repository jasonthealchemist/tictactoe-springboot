package com.svi.training.tictactoe_springboot.service;

import com.svi.training.tictactoe_springboot.dto.request.player.RegisterPlayerRequest;
import com.svi.training.tictactoe_springboot.dto.response.ApiResponse;
import com.svi.training.tictactoe_springboot.dto.response.ListResponse;
import com.svi.training.tictactoe_springboot.dto.response.game.GameSummaryResponse;
import com.svi.training.tictactoe_springboot.dto.response.player.PageResponse;
import com.svi.training.tictactoe_springboot.dto.response.player.PlayerResponse;

public interface PlayerService {

    ApiResponse register(RegisterPlayerRequest request);

    ListResponse<PlayerResponse> getPlayers();

    PageResponse<GameSummaryResponse> getGames(String playerid, int page, int size);

    PageResponse<GameSummaryResponse> getLegacyGames(String playerid, String page, String size);
}
