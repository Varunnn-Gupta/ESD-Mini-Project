package com.esd.salary.exception;

import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(String timestamp, int status, String error, String message, List<String> details) {

    public static ErrorResponse of(HttpStatus status, String message) {
        return new ErrorResponse(Instant.now().toString(), status.value(), status.getReasonPhrase(), message, List.of());
    }

    public static ErrorResponse of(HttpStatus status, String message, List<String> details) {
        return new ErrorResponse(Instant.now().toString(), status.value(), status.getReasonPhrase(), message, details);
    }
}
