package com.eduportal.courseservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateModuleRequest(
        @NotBlank(message = "Module title is required")
        @Size(max = 200)
        String title,

        @Size(max = 1000)
        String description


) {}
