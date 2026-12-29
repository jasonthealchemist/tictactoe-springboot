package com.svi.training.tictactoe_springboot.repository;

import com.svi.training.tictactoe_springboot.entity.Player;

import java.util.List;
import java.util.Optional;

public interface PlayerRepository {

    void save(Player player);

    Optional<Player> findById(String playerid);

    List<Player> findAll();

    List<String> findGameIds(String playerid);

    void addGameIfAbsent(String playerid, String gameid);
}
