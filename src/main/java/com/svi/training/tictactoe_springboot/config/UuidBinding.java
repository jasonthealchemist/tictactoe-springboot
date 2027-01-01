package com.svi.training.tictactoe_springboot.config;

import com.svi.training.tictactoe_springboot.util.Ids;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;

import java.beans.PropertyEditorSupport;
import java.util.UUID;

@ControllerAdvice
public class UuidBinding {

    @InitBinder
    public void bindUuid(WebDataBinder binder) {
        // Java accepts shortened IDs like 1-1-1-1-1. The API requires the full UUID.
        binder.registerCustomEditor(UUID.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                setValue(Ids.parse(text));
            }
        });
    }
}
