package com.eduportal.userservice.dto;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(

        @Size(max = 500)
        String bio,

        @Size(max = 20)
        String phone,

        String profilePicUrl
) {}
