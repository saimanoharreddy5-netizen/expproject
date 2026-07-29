package com.eduportal.userservice.service;

import com.eduportal.userservice.dto.UpdateProfileRequest;
import com.eduportal.userservice.dto.UserDto;
import com.eduportal.userservice.entity.User;
import com.eduportal.userservice.entity.UserProfile;
import com.eduportal.userservice.exception.ResourceNotFoundException;
import com.eduportal.userservice.repository.UserProfileRepository;
import com.eduportal.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/*
 * TEACHING: How to get the currently authenticated user in a service method?
 *
 * SecurityContextHolder.getContext().getAuthentication().getName()
 * → returns the username (email in our case) set by JwtAuthenticationFilter
 *
 * This is the standard Spring Security way to get the current user.
 * In controllers you can also use: @AuthenticationPrincipal UserDetails userDetails
 *
 * @Transactional(readOnly = true):
 * - Tells Hibernate this is a read-only transaction
 * - Slight performance optimization: Hibernate skips dirty checking (no need to track changes)
 * - Use on all read-only service methods as a good practice
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;

    @Transactional(readOnly = true)
    public UserDto getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", 0L));
        return UserDto.fromEntity(user);
    }

    @Transactional(readOnly = true)
    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        return UserDto.fromEntity(user);
    }

    @Transactional
    public UserDto updateProfile(UpdateProfileRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Get or create profile
        UserProfile profile = user.getProfile();
        if (profile == null) {
            profile = new UserProfile(user);
            user.setProfile(profile);
        }

        // Only update fields that are provided (null-safe update)
        if (request.bio() != null) profile.setBio(request.bio());
        if (request.phone() != null) profile.setPhone(request.phone());
        if (request.profilePicUrl() != null) profile.setProfilePicUrl(request.profilePicUrl());

        // Save profile explicitly (user.getProfile() is LAZY, Hibernate tracks it)
        userProfileRepository.save(profile);

        return UserDto.fromEntity(user);
    }
}
