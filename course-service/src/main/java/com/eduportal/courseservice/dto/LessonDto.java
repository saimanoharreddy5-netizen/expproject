package com.eduportal.courseservice.dto;

import com.eduportal.courseservice.entity.Lesson;

import java.time.LocalDateTime;

public record LessonDto(
        Long id,
        String title,
        String content,
        Lesson.LessonType type,
        Integer durationMinutes,
        Integer orderIndex,
        LocalDateTime createdAt
) {
    public static LessonDto fromEntity(Lesson l) {
        return new LessonDto(l.getId(), l.getTitle(), l.getContent(),
                l.getType(), l.getDurationMinutes(), l.getOrderIndex(), l.getCreatedAt());
    }
}
