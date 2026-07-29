package com.eduportal.courseservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateCourseRequest(
        @NotBlank(message = "Course title is required")
        @Size(max = 200)
        String title,

        @Size(max = 2000)
        String description,

        @NotNull(message = "Category ID is required")
        Long categoryId,

        @PositiveOrZero(message = "Price must be zero or positive")
        BigDecimal price
) {}
