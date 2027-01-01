package com.svi.training.tictactoe_springboot.service.impl;

import com.svi.training.tictactoe_springboot.entity.GameMove;
import com.svi.training.tictactoe_springboot.entity.Player;
import com.svi.training.tictactoe_springboot.enums.Symbol;
import com.svi.training.tictactoe_springboot.repository.GameRepository;
import com.svi.training.tictactoe_springboot.repository.PlayerRepository;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
class GameHistory {

    private final GameRepository games;
    private final PlayerRepository players;

    GameHistory(GameRepository games, PlayerRepository players) {
        this.games = games;
        this.players = players;
    }

    List<GameMove> read(UUID gameId) {
        Map<UUID, Optional<Player>> profiles = new HashMap<>();
        return games.findMoves(gameId).stream()
                .sorted(Comparator.comparing(GameMove::datesave))
                .map(move -> {
                    String name = profiles.computeIfAbsent(move.playerid(), players::findById)
                            .map(Player::name)
                            .orElseGet(() -> displayName(move.playerName(), move.symbol()));
                    return new GameMove(move.gameid(), move.playerid(), name,
                            move.symbol(), move.location(), move.datesave(), move.roomCode());
                })
                .toList();
    }

    static String displayName(String name, Symbol symbol) {
        return name == null || name.isBlank() ? "Player " + symbol : name.trim();
    }
}
