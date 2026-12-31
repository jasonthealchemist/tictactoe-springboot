package com.svi.training.tictactoe_springboot.service;

import com.svi.training.tictactoe_springboot.dto.request.room.RoomRequest;
import com.svi.training.tictactoe_springboot.dto.response.ApiResponse;
import com.svi.training.tictactoe_springboot.dto.response.ListResponse;
import com.svi.training.tictactoe_springboot.dto.response.room.RoomResponse;
import com.svi.training.tictactoe_springboot.dto.response.room.RoomStateResponse;

public interface RoomService {

    RoomStateResponse getRoom(String roomid);

    RoomResponse create(RoomRequest request);

    RoomResponse join(String roomid, RoomRequest request);

    ApiResponse leave(String roomid, RoomRequest request);

    RoomResponse rematch(String roomid, RoomRequest request);

    ListResponse<RoomResponse> getRooms();
}
