package com.svi.training.tictactoe_springboot.controller;

import com.svi.training.tictactoe_springboot.dto.request.player.RegisterPlayerRequest;
import com.svi.training.tictactoe_springboot.dto.response.ApiResponse;
import com.svi.training.tictactoe_springboot.dto.response.ListResponse;
import com.svi.training.tictactoe_springboot.dto.response.game.GameSummaryResponse;
import com.svi.training.tictactoe_springboot.dto.response.player.HistoryPlayerResponse;
import com.svi.training.tictactoe_springboot.dto.response.player.PageResponse;
import com.svi.training.tictactoe_springboot.dto.response.player.PlayerResponse;
import com.svi.training.tictactoe_springboot.service.PlayerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class PlayerController {

    private final PlayerService service;

    public PlayerController(PlayerService service) {
        this.service = service;
    }

    @GetMapping({"/v1/players", "/api/v1/players", "/tictactoe-ws/api/v1/players"})
    public ListResponse<PlayerResponse> getPlayers() {
        return service.getPlayers();
    }

    @GetMapping(value = "/v1/players", params = "withGames=true")
    public ListResponse<HistoryPlayerResponse> getHistoryPlayers() {
        return service.getHistoryPlayers();
    }

    @PostMapping("/v1/players/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse register(@Valid @RequestBody RegisterPlayerRequest request) {
        return service.register(request);
    }

    @GetMapping({"/v1/player/{playerid}/games", "/v1/players/{playerid}/games"})
    public PageResponse<GameSummaryResponse> getGames(
            @PathVariable UUID playerid,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "0") int size) {
        return service.getGames(playerid, page, size);
    }
}
