package com.eduportal.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/*
 * TEACHING: Java 16+ Records are perfect for immutable DTOs.
 * A record auto-generates: constructor, getters, equals, hashCode, toString.
 * Bean Validation annotations work on record components the same way as fields.
 *
 * @NotBlank: fails if null OR empty string OR whitespace-only
 * @Email: must match email pattern
 * @Size: length constraints
 * @Pattern: regex validation
 *
 * These are validated when @Valid is on the controller method parameter.
 */
public record RegisterRequest(

        @NotBlank(message = "First name is required")
        @Size(max = 50)
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 50)
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 100, message = "Password must be 6-100 characters")
        String password,

        // Must be "STUDENT" or "INSTRUCTOR" - validated in service layer
        @Pattern(regexp = "STUDENT|INSTRUCTOR", message = "Role must be STUDENT or INSTRUCTOR")
        String role
) {}
