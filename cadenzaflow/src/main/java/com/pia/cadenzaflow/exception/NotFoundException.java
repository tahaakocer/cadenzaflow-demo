package com.pia.cadenzaflow.exception;

import lombok.Builder;

@Builder
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
