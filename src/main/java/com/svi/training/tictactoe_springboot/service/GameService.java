package com.svi.training.tictactoe_springboot.service;

import com.svi.training.tictactoe_springboot.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe_springboot.dto.response.ApiResponse;
import com.svi.training.tictactoe_springboot.dto.response.ListResponse;
import com.svi.training.tictactoe_springboot.dto.response.game.GameIdResponse;
import com.svi.training.tictactoe_springboot.dto.response.game.GameMoveResponse;

import java.util.UUID;

public interface GameService {

    ApiResponse saveMove(SaveMoveRequest request);

    ListResponse<GameMoveResponse> getGame(UUID gameid);

    ListResponse<GameIdResponse> getAllGames();
}
