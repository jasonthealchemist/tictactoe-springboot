package com.svi.training.tictactoe_springboot.repository;

import com.svi.training.tictactoe_springboot.entity.GameMove;

import java.util.List;

public interface GameRepository {

    boolean exists(String id);

    void saveMove(GameMove move);

    List<GameMove> findMoves(String gameid);

    List<String> findAllGameIds();

    List<String> findUnindexedGames(String playerid);
}
