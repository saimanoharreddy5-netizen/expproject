package com.eduportal.userservice.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;

/*
 * TEACHING: Standardized error response body.
 * All error responses from ALL services follow this shape.
 * This makes it easy for clients to parse errors predictably.
 *
 * @JsonInclude(NON_NULL): "errors" field is omitted from JSON when null.
 * Keeps the response clean for single-field errors.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        int status,
        String error,
        String message,
        LocalDateTime timestamp,
        List<String> errors  // for validation errors (multiple field errors)
) {
    public static ErrorResponse of(int status, String error, String message) {
        return new ErrorResponse(status, error, message, LocalDateTime.now(), null);
    }

    public static ErrorResponse ofValidation(int status, List<String> errors) {
        return new ErrorResponse(status, "Validation Failed", "Request validation failed",
                LocalDateTime.now(), errors);
    }
}
