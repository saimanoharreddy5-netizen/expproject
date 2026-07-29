package com.eduportal.enrollmentservice.dto;

import jakarta.validation.constraints.NotNull;

public record EnrollRequest(@NotNull(message = "Course ID is required") Long courseId) {}
