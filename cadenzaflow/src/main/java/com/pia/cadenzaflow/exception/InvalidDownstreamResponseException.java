package com.pia.cadenzaflow.exception;

public class InvalidDownstreamResponseException extends RuntimeException {
    public InvalidDownstreamResponseException(String message) {
        super(message);
    }
}
