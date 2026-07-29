package com.eduportal.courseservice.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(int status, String error, String message,
                             LocalDateTime timestamp, List<String> errors) {
    public static ErrorResponse of(int status, String error, String message) {
        return new ErrorResponse(status, error, message, LocalDateTime.now(), null);
    }
    public static ErrorResponse ofValidation(int status, List<String> errors) {
        return new ErrorResponse(status, "Validation Failed", "Request validation failed",
                LocalDateTime.now(), errors);
    }
}
