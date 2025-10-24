package com.pia.cadenzaflow.exception;

import com.pia.cadenzaflow.dto.GeneralResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
@Slf4j
public class GeneralExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<GeneralResponse<?>> handleNotFoundException(NotFoundException ex) {
        GeneralResponse<?> errorResponse = GeneralResponse.builder()
                .code(HttpStatus.NOT_FOUND.value())
                .message(ex.getMessage())
                .data(null)
                .build();

        log.error("[NOT_FOUND] {}", ex.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ParameterResolutionException.class)
    public ResponseEntity<GeneralResponse<?>> handleParameterResolutionException(ParameterResolutionException ex) {
        GeneralResponse<?> errorResponse = GeneralResponse.builder()
                .code(HttpStatus.BAD_REQUEST.value())
                .message(ex.getMessage())
                .data(null)
                .build();

        log.error("[BAD_REQUEST / PARAM_RESOLUTION] {}", ex.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DownstreamClientException.class)
    public ResponseEntity<GeneralResponse<?>> handleDownstreamClientException(DownstreamClientException ex) {
        HttpStatus status = HttpStatus.resolve(ex.getStatusCode());
        if (status == null || status.is5xxServerError()) {
            status = HttpStatus.BAD_GATEWAY;
        }

        GeneralResponse<?> errorResponse = GeneralResponse.builder()
                .code(status.value())
                .message(ex.getMessage())
                .data(null)
                .build();

        log.error("[DOWNSTREAM_4XX] status={}, body={}", ex.getStatusCode(), ex.getResponseBody());
        return new ResponseEntity<>(errorResponse, status);
    }

    @ExceptionHandler(DownstreamServerException.class)
    public ResponseEntity<GeneralResponse<?>> handleDownstreamServerException(DownstreamServerException ex) {
        HttpStatus status = HttpStatus.BAD_GATEWAY;

        GeneralResponse<?> errorResponse = GeneralResponse.builder()
                .code(status.value())
                .message("Upstream service error: " + ex.getStatusCode())
                .data(null)
                .build();

        log.error("[DOWNSTREAM_5XX] status={}, body={}", ex.getStatusCode(), ex.getResponseBody());
        return new ResponseEntity<>(errorResponse, status);
    }

    @ExceptionHandler(InvalidDownstreamResponseException.class)
    public ResponseEntity<GeneralResponse<?>> handleInvalidDownstreamResponseException(InvalidDownstreamResponseException ex) {
        HttpStatus status = HttpStatus.BAD_GATEWAY;

        GeneralResponse<?> errorResponse = GeneralResponse.builder()
                .code(status.value())
                .message(ex.getMessage())
                .data(null)
                .build();

        log.error("[INVALID_DOWNSTREAM_RESPONSE] {}", ex.getMessage());
        return new ResponseEntity<>(errorResponse, status);
    }

    @ExceptionHandler(ServiceCallException.class)
    public ResponseEntity<GeneralResponse<?>> handleServiceCallException(ServiceCallException ex) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        GeneralResponse<?> errorResponse = GeneralResponse.builder()
                .code(status.value())
                .message(ex.getMessage())
                .data(null)
                .build();

        log.error("[SERVICE_CALL_EXCEPTION] {}", ex.getMessage(), ex);
        return new ResponseEntity<>(errorResponse, status);
    }

    // en sona fallback koymak iyi fikir
    @ExceptionHandler(Exception.class)
    public ResponseEntity<GeneralResponse<?>> handleGenericException(Exception ex) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        GeneralResponse<?> errorResponse = GeneralResponse.builder()
                .code(status.value())
                .message("Unexpected error occurred")
                .data(null)
                .build();

        log.error("[UNHANDLED_EXCEPTION] {}", ex.getMessage(), ex);
        return new ResponseEntity<>(errorResponse, status);
    }
}
