package com.torneos.common;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public String manejarError(RuntimeException e, Model model) {
        model.addAttribute("mensaje", e.getMessage());
        return "error-msg";
    }
}
