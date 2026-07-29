package com.eduportal.enrollmentservice.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateProgressRequest(
        @NotNull Long lessonId,
        @NotNull Boolean completed
) {}
