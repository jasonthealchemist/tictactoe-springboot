package com.svi.training.tictactoe_springboot.controller;

import com.svi.training.tictactoe_springboot.dto.response.ListResponse;
import com.svi.training.tictactoe_springboot.dto.response.game.GameMoveResponse;
import com.svi.training.tictactoe_springboot.service.GameService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class GameDetailsController {

    private final GameService service;

    public GameDetailsController(GameService service) {
        this.service = service;
    }

    @GetMapping({"/v1/game/{gameid}", "/api/v1/game/{gameid}", "/tictactoe-ws/api/v1/game/{gameid}"})
    public ListResponse<GameMoveResponse> getGame(@PathVariable UUID gameid) {
        return service.getGame(gameid);
    }
}
