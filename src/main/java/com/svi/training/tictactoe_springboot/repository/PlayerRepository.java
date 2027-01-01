package com.svi.training.tictactoe_springboot.repository;

import com.svi.training.tictactoe_springboot.entity.Player;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlayerRepository {

    void save(Player player);

    Optional<Player> findById(UUID playerid);

    List<Player> findAll();

    List<UUID> findGameIds(UUID playerid);

    void addGameIfAbsent(UUID playerid, UUID gameid);
}
