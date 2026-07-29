package com.eduportal.userservice.dto;

import com.eduportal.userservice.entity.User;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

/*
 * TEACHING: UserDto is what we return from GET /api/users endpoints.
 * It's a safe "view" of the User entity - NO password, no internal fields.
 *
 * fromEntity() is a static factory method that converts Entity -> DTO.
 * This mapping logic could also live in a dedicated Mapper class,
 * or use MapStruct to auto-generate it. For clarity we do it manually here.
 */
public record UserDto(
        Long id,
        String email,
        String firstName,
        String lastName,
        boolean active,
        Set<String> roles,
        LocalDateTime createdAt,
        UserProfileDto profile
) {
    public static UserDto fromEntity(User user) {
        Set<String> roleNames = user.getRoles().stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toSet());

        UserProfileDto profileDto = user.getProfile() != null
                ? UserProfileDto.fromEntity(user.getProfile())
                : null;

        return new UserDto(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.isActive(),
                roleNames,
                user.getCreatedAt(),
                profileDto
        );
    }
}
