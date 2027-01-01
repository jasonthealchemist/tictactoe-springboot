package com.svi.training.tictactoe_springboot.repository;

import com.svi.training.tictactoe_springboot.entity.GameMove;

import java.util.List;
import java.util.UUID;

public interface GameRepository {

    boolean exists(UUID id);

    void saveMove(GameMove move);

    List<GameMove> findMoves(UUID gameid);

    List<UUID> findAllGameIds();

    List<UUID> findUnindexedGames(UUID playerid);
}
