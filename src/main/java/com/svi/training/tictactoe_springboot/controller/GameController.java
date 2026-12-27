package com.svi.training.tictactoe_springboot.controller;
import com.svi.training.tictactoe_springboot.dto.response.*;
import com.svi.training.tictactoe_springboot.dto.response.game.*;
import com.svi.training.tictactoe_springboot.dto.request.game.*;

import com.svi.training.tictactoe_springboot.service.GameService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/v1/games")
public class GameController {
 private final GameService service;
 public GameController(GameService service){this.service=service;}
 @PostMapping("/save") public ApiResponse saveMove(@Valid @RequestBody SaveMoveRequest request){return service.saveMove(request);}
 @GetMapping public ListResponse<GameSummaryResponse> getAllGames(){return service.getAllGames();}
 @GetMapping("/{gameid}") public ListResponse<GameMoveResponse> getGame(@PathVariable String gameid){return service.getGame(gameid);}
}





