package com.svi.training.tictactoe_springboot.repository;

import com.svi.training.tictactoe_springboot.entity.GameMove;

import java.util.List;

public interface GameRepository {

    void saveMove(GameMove move);

    List<GameMove> findMoves(String gameid);

    List<String> findAllGameIds();
}
