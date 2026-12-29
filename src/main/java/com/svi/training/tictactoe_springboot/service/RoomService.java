package com.svi.training.tictactoe_springboot.service;

import com.svi.training.tictactoe_springboot.dto.request.room.RoomRequest;
import com.svi.training.tictactoe_springboot.dto.response.ApiResponse;
import com.svi.training.tictactoe_springboot.dto.response.ListResponse;
import com.svi.training.tictactoe_springboot.dto.response.room.RoomResponse;

public interface RoomService {

    RoomResponse create(RoomRequest request);

    RoomResponse join(String roomid, RoomRequest request);

    ApiResponse leave(String roomid, RoomRequest request);

    ListResponse<RoomResponse> getRooms();
}
