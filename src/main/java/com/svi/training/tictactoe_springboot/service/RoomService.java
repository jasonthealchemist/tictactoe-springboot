package com.svi.training.tictactoe_springboot.service;
import com.svi.training.tictactoe_springboot.dto.response.*;
import com.svi.training.tictactoe_springboot.dto.response.room.*;
import com.svi.training.tictactoe_springboot.dto.request.room.*;

public interface RoomService { RoomResponse create(String playerid); RoomResponse join(String roomid,String playerid); ApiResponse leave(String roomid,String playerid); ListResponse<RoomResponse> getRooms(); }





