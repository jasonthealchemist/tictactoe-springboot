package com.svi.training.tictactoe_springboot.controller;

import com.svi.training.tictactoe_springboot.dto.request.game.SaveMoveRequest;
import com.svi.training.tictactoe_springboot.dto.request.player.RegisterPlayerRequest;
import com.svi.training.tictactoe_springboot.dto.response.ApiResponse;
import com.svi.training.tictactoe_springboot.dto.response.game.GameSummaryResponse;
import com.svi.training.tictactoe_springboot.dto.response.player.PageResponse;
import com.svi.training.tictactoe_springboot.service.GameService;
import com.svi.training.tictactoe_springboot.service.PlayerService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping({"/api/v1", "/tictactoe-ws/api/v1"})
public class LegacyController {

    private final GameService games;
    private final PlayerService players;

    public LegacyController(GameService games, PlayerService players) {
        this.games = games;
        this.players = players;
    }

    @PostMapping("/players/register")
    public ApiResponse register(@Valid @RequestBody RegisterPlayerRequest request) {
        return players.register(request);
    }

    @GetMapping("/players/{playerid}/games")
    public PageResponse<GameSummaryResponse> getGames(
            @PathVariable UUID playerid,
            @RequestParam(defaultValue = "1") String page,
            @RequestParam(defaultValue = "0") String size) {
        return players.getLegacyGames(playerid, page, size);
    }

    @PostMapping("/games/save")
    public ApiResponse saveMove(@Valid @RequestBody SaveMoveRequest request) {
        return games.saveMove(request);
    }
}
