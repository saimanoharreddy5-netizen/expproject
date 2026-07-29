package com.eduportal.courseservice.dto;

import com.eduportal.courseservice.entity.Lesson;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateLessonRequest(
        @NotBlank(message = "Lesson title is required")
        @Size(max = 200)
        String title,

        String content,

        @NotNull(message = "Lesson type is required")
        Lesson.LessonType type,

        @Positive
        Integer durationMinutes
) {}
