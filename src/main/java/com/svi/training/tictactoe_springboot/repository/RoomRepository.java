package com.svi.training.tictactoe_springboot.repository;

import com.svi.training.tictactoe_springboot.entity.Room;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoomRepository {

    void save(Room room);

    Optional<Room> findById(UUID roomid);

    List<Room> findAll();

    Optional<Room> findByGameId(UUID gameid);

    boolean isClosed(UUID gameid);

    void close(Room room);
}
