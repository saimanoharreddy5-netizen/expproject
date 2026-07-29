package com.eduportal.userservice.dto;

import com.eduportal.userservice.entity.UserProfile;

public record UserProfileDto(
        Long id,
        String bio,
        String phone,
        String profilePicUrl
) {
    public static UserProfileDto fromEntity(UserProfile profile) {
        return new UserProfileDto(
                profile.getId(),
                profile.getBio(),
                profile.getPhone(),
                profile.getProfilePicUrl()
        );
    }
}
