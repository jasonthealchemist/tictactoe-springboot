package com.svi.training.tictactoe_springboot.repository;

import com.svi.training.tictactoe_springboot.entity.Room;

import java.util.List;
import java.util.Optional;

public interface RoomRepository {

    void save(Room room);

    Optional<Room> findById(String roomid);

    List<Room> findAll();

    Optional<Room> findByGameId(String gameid);

    boolean isClosed(String gameid);

    void close(Room room);
}
