package com.eduportal.courseservice.dto;

// DTO to receive user data from user-service via Feign client.
// Matches the UserDto structure returned by GET /api/users/internal/{id}
public record InstructorDto(
        Long id,
        String email,
        String firstName,
        String lastName
) {}
