package com.svi.training.tictactoe_springboot.repository;

import com.svi.training.tictactoe_springboot.entity.Room;

import java.util.List;
import java.util.Optional;

public interface RoomRepository {

    void save(Room room);

    Optional<Room> findById(String roomid);

    List<Room> findAll();

    void delete(String roomid);
}
