package com.eduportal.userservice.controller;

import com.eduportal.userservice.dto.UpdateProfileRequest;
import com.eduportal.userservice.dto.UserDto;
import com.eduportal.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/*
 * TEACHING: @PreAuthorize is method-level security (requires @EnableMethodSecurity).
 * It runs BEFORE the method executes.
 *
 * hasRole('ADMIN') checks if the authenticated user has ROLE_ADMIN authority.
 * hasAnyRole('STUDENT', 'INSTRUCTOR') - either role works.
 * isAuthenticated() - any logged-in user.
 *
 * /api/users/internal/{id} - used by other microservices to look up user details.
 * In production, this endpoint is NOT exposed publicly (API Gateway would block it).
 * Other services call it via internal network only.
 * In SecurityConfig we permit this path so it doesn't need a JWT.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // GET /api/users/me - returns the currently authenticated user's data
    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser() {
        return ResponseEntity.ok(userService.getCurrentUser());
    }

    // PUT /api/users/me/profile - update bio, phone, profile pic
    @PutMapping("/me/profile")
    public ResponseEntity<UserDto> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(userService.updateProfile(request));
    }

    // GET /api/users/{id} - get any user by ID (ADMIN only for external use)
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    // GET /api/users/internal/{id} - internal endpoint for microservice-to-microservice calls
    // Allowed without JWT (secured by network boundary, not JWT)
    @GetMapping("/internal/{id}")
    public ResponseEntity<UserDto> getUserByIdInternal(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }
}
