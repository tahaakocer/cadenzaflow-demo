package com.pia.cadenzaflow.exception;

public class ServiceCallException extends RuntimeException {
    public ServiceCallException(String message, Throwable cause) {
        super(message, cause);
    }

    public ServiceCallException(String message) {
        super(message);
    }
}
