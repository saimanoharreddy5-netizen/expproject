package com.eduportal.courseservice.dto;

import com.eduportal.courseservice.entity.Course;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateCourseRequest(
        @Size(max = 200) String title,
        @Size(max = 2000) String description,
        Long categoryId,
        @PositiveOrZero BigDecimal price,
        Course.CourseStatus status
) {}
