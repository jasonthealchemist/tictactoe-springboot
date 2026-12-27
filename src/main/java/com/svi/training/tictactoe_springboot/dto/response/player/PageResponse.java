package com.svi.training.tictactoe_springboot.dto.response.player;
import java.util.List;
public record PageResponse<T>(List<T> list, MetadataResponse metadata, String msg) { }





