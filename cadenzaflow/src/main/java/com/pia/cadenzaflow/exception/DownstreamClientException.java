package com.pia.cadenzaflow.exception;

import lombok.Getter;

@Getter
public class DownstreamClientException extends RuntimeException {
    private final int statusCode;
    private final String responseBody;

    public DownstreamClientException(int statusCode, String responseBody) {
        super("Downstream returned " + statusCode + " with body: " + responseBody);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

}
