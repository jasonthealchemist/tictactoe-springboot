package com.svi.training.tictactoe_springboot.service;
import com.svi.training.tictactoe_springboot.dto.response.*;
import com.svi.training.tictactoe_springboot.dto.response.game.*;
import com.svi.training.tictactoe_springboot.dto.request.game.*;

public interface GameService { ApiResponse saveMove(SaveMoveRequest request); ListResponse<GameMoveResponse> getGame(String gameid); ListResponse<GameSummaryResponse> getAllGames(); }





