package com.eduportal.userservice.dto;

import java.util.Set;

/*
 * TEACHING: Response DTO returned after successful login or register.
 * Contains the JWT token + basic user info so the client doesn't need
 * a second API call to get the current user's details.
 *
 * Notice: NO password field here. Entity has it, DTO doesn't.
 * This is one of the main reasons we use DTOs - control over what gets exposed.
 */
public record AuthResponse(
        String token,
        String tokenType,    // always "Bearer"
        Long userId,
        String email,
        String firstName,
        String lastName,
        Set<String> roles
) {
    // Convenience factory method
    public static AuthResponse of(String token, Long id, String email,
                                   String firstName, String lastName, Set<String> roles) {
        return new AuthResponse(token, "Bearer", id, email, firstName, lastName, roles);
    }
}
