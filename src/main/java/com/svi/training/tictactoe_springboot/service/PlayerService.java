package com.svi.training.tictactoe_springboot.service;
import com.svi.training.tictactoe_springboot.dto.response.*;
import com.svi.training.tictactoe_springboot.dto.response.player.*;
import com.svi.training.tictactoe_springboot.dto.response.game.GameSummaryResponse;
import com.svi.training.tictactoe_springboot.dto.request.player.*;

import java.util.List;
public interface PlayerService { ApiResponse register(RegisterPlayerRequest request); ListResponse<PlayerResponse> getPlayers(); PageResponse<GameSummaryResponse> getGames(String playerid, int page, int size); }







