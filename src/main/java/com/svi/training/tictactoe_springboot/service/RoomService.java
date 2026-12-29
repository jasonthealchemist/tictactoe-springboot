package com.svi.training.tictactoe_springboot.service;

import com.svi.training.tictactoe_springboot.dto.response.ApiResponse;
import com.svi.training.tictactoe_springboot.dto.response.ListResponse;
import com.svi.training.tictactoe_springboot.dto.response.room.RoomResponse;

public interface RoomService {

    RoomResponse create(String playerid);

    RoomResponse join(String roomid, String playerid);

    ApiResponse leave(String roomid, String playerid);

    ListResponse<RoomResponse> getRooms();
}
