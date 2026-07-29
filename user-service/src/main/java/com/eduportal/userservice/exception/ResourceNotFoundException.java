package com.eduportal.userservice.exception;

/*
 * TEACHING: Custom exception hierarchy.
 * Extend RuntimeException (unchecked) so callers don't need try/catch.
 * Spring's @Transactional rolls back on RuntimeException by default.
 *
 * ResourceNotFoundException → 404 Not Found
 * DuplicateEmailException   → 409 Conflict
 *
 * These are caught by GlobalExceptionHandler and turned into proper HTTP responses.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " not found with id: " + id);
    }
}
