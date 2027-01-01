package com.svi.training.tictactoe_springboot.controller;

import com.svi.training.tictactoe_springboot.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe_springboot.dto.response.ApiResponse;
import com.svi.training.tictactoe_springboot.dto.response.ListResponse;
import com.svi.training.tictactoe_springboot.dto.response.game.GameIdResponse;
import com.svi.training.tictactoe_springboot.dto.response.game.GameMoveResponse;
import com.svi.training.tictactoe_springboot.service.GameService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class GameController {

    private final GameService service;

    public GameController(GameService service) {
        this.service = service;
    }

    // The React client registers the name once and sends the original five move fields.
    @PostMapping("/v1/game/save")
    public ApiResponse saveGameMove(@Valid @RequestBody SaveMoveRequest request) {
        return service.saveMove(request);
    }

    @PostMapping("/v1/games/save")
    public ApiResponse saveMove(
            @Validated(SaveMoveRequest.WithName.class) @RequestBody SaveMoveRequest request) {
        return service.saveMove(request);
    }

    @GetMapping({"/v1/games", "/api/v1/games", "/tictactoe-ws/api/v1/games"})
    public ListResponse<GameIdResponse> getAllGames() {
        return service.getAllGames();
    }

    @GetMapping({"/v1/games/{gameid}", "/api/v1/games/{gameid}", "/tictactoe-ws/api/v1/games/{gameid}"})
    public ListResponse<GameMoveResponse> getGame(@PathVariable UUID gameid) {
        return service.getGame(gameid);
    }
}
