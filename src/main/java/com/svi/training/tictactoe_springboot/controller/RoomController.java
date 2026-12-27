package com.svi.training.tictactoe_springboot.controller;
import com.svi.training.tictactoe_springboot.dto.response.*;
import com.svi.training.tictactoe_springboot.dto.response.room.*;
import com.svi.training.tictactoe_springboot.dto.request.room.*;

import com.svi.training.tictactoe_springboot.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/v1/rooms")
public class RoomController {
 private final RoomService service;
 public RoomController(RoomService service){this.service=service;}
 @GetMapping public ListResponse<RoomResponse> getRooms(){return service.getRooms();}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public RoomResponse create(@Valid @RequestBody RoomRequest request){return service.create(request.playerid());}
 @PostMapping("/{roomid}/join") public RoomResponse join(@PathVariable String roomid,@Valid @RequestBody RoomRequest request){return service.join(roomid,request.playerid());}
 @PostMapping("/{roomid}/leave") public ApiResponse leave(@PathVariable String roomid,@Valid @RequestBody RoomRequest request){return service.leave(roomid,request.playerid());}
}





