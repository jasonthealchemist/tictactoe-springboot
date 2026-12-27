package com.svi.training.tictactoe_springboot.controller;
import com.svi.training.tictactoe_springboot.dto.response.*;
import com.svi.training.tictactoe_springboot.dto.response.player.*;
import com.svi.training.tictactoe_springboot.dto.response.game.GameSummaryResponse;
import com.svi.training.tictactoe_springboot.dto.request.player.*;

import com.svi.training.tictactoe_springboot.service.PlayerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/v1/players")
public class PlayerController {
 private final PlayerService service;
 public PlayerController(PlayerService service){this.service=service;}
 @GetMapping public ListResponse<PlayerResponse> getPlayers(){return service.getPlayers();}
 @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED) public ApiResponse register(@Valid @RequestBody RegisterPlayerRequest request){return service.register(request);}
 @GetMapping("/{playerid}/games") public PageResponse<GameSummaryResponse> getGames(@PathVariable String playerid,@RequestParam(defaultValue="1") int page,@RequestParam(defaultValue="0") int size){return service.getGames(playerid,page,size);}
}







