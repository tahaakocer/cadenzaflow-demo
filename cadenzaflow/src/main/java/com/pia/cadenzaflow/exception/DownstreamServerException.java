package com.pia.cadenzaflow.exception;

import lombok.Getter;

@Getter
public class DownstreamServerException extends RuntimeException {
    private final int statusCode;
    private final String responseBody;

    public DownstreamServerException(int statusCode, String responseBody) {
        super("Downstream 5xx error " + statusCode + " with body: " + responseBody);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

}
