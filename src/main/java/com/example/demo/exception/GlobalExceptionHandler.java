
package com.example.demo.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    // Handles resource not found errors
    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFound(
            ResourceNotFoundException ex,
            Model model,
            HttpServletRequest request,
            HttpServletResponse response) {

        response.setStatus(HttpServletResponse.SC_NOT_FOUND);

        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("requestUri", request.getRequestURI());

        return "error/404";
    }

    // Handles all other unexpected errors
    @ExceptionHandler(Exception.class)
    public String handleGlobalException(
            Exception ex,
            Model model,
            HttpServletRequest request,
            HttpServletResponse response) {

        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

        model.addAttribute(
                "errorMessage",
                "Something went wrong! Please try again later."
        );

        model.addAttribute("requestUri", request.getRequestURI());

        return "error/500";
    }
}
