package com.esd.salary.exception;

import org.springframework.http.HttpStatus;

/** Expected, business-level errors. Always mapped to a clean JSON response, never a 500. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
