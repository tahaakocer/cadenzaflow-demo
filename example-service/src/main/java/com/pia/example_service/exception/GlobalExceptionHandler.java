package com.pia.example_service.exception;

import com.pia.example_service.controller.GeneralResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidJwtException.class)
    public ResponseEntity<GeneralResponse<?>> handleInvalidJwtException(InvalidJwtException ex) {
        GeneralResponse<?> errorResponse = GeneralResponse.builder()
                .code(HttpStatus.UNAUTHORIZED.toString())
                .message(ex.getMessage())
                .data(null)
                .build();

        log.error("[UNAUTHORIZED] {}", ex.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.UNAUTHORIZED);
    }

    // en sona fallback koymak iyi fikir
    @ExceptionHandler(Exception.class)
    public ResponseEntity<GeneralResponse<?>> handleGenericException(Exception ex) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        GeneralResponse<?> errorResponse = GeneralResponse.builder()
                .code(status.toString())
                .message("Unexpected error occurred")
                .data(null)
                .build();

        log.error("[UNHANDLED_EXCEPTION] {}", ex.getMessage(), ex);
        return new ResponseEntity<>(errorResponse, status);
    }
}
