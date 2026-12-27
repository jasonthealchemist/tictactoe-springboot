package com.svi.training.tictactoe_springboot.dto.response;
import java.util.List;
public record ListResponse<T>(List<T> list, String msg) { }





