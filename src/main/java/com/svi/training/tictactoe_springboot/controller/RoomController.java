package com.svi.training.tictactoe_springboot.controller;

import com.svi.training.tictactoe_springboot.dto.request.room.RoomRequest;
import com.svi.training.tictactoe_springboot.dto.response.ApiResponse;
import com.svi.training.tictactoe_springboot.dto.response.ListResponse;
import com.svi.training.tictactoe_springboot.dto.response.room.RoomResponse;
import com.svi.training.tictactoe_springboot.dto.response.room.RoomStateResponse;
import com.svi.training.tictactoe_springboot.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/v1/rooms", "/api/v1/rooms", "/tictactoe-ws/api/v1/rooms"})
public class RoomController {

    private final RoomService service;

    public RoomController(RoomService service) {
        this.service = service;
    }

    @GetMapping
    public ListResponse<RoomResponse> getRooms() {
        return service.getRooms();
    }

    @GetMapping("/{roomid}")
    public RoomStateResponse getRoom(@PathVariable String roomid) {
        return service.getRoom(roomid);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse create(@Valid @RequestBody RoomRequest request) {
        return service.create(request);
    }

    @PostMapping("/{roomid}/join")
    public RoomResponse join(@PathVariable String roomid, @Valid @RequestBody RoomRequest request) {
        return service.join(roomid, request);
    }

    @PostMapping("/{roomid}/leave")
    public ApiResponse leave(@PathVariable String roomid, @Valid @RequestBody RoomRequest request) {
        return service.leave(roomid, request);
    }

    @PostMapping("/{roomid}/rematch")
    public RoomResponse rematch(@PathVariable String roomid, @Valid @RequestBody RoomRequest request) {
        return service.rematch(roomid, request);
    }
}
