package com.sfj.digitalportal.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public String handleException(Exception ex, Model model) {
        log.error("An error occurred: {}", ex.getMessage(), ex);
        model.addAttribute("error", ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred. Please try again.");
        return "error";
    }

    @ExceptionHandler(RuntimeException.class)
    public String handleRuntimeException(RuntimeException ex, Model model) {
        log.error("Runtime exception: {}", ex.getMessage(), ex);
        model.addAttribute("error", ex.getMessage() != null ? ex.getMessage() : "An unexpected runtime error occurred.");
        return "error";
    }
}
