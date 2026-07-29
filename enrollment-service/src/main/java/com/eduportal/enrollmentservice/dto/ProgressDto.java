package com.eduportal.enrollmentservice.dto;

import com.eduportal.enrollmentservice.entity.LessonProgress;

import java.time.LocalDateTime;

public record ProgressDto(Long id, Long lessonId, boolean completed, LocalDateTime completedAt) {
    public static ProgressDto fromEntity(LessonProgress p) {
        return new ProgressDto(p.getId(), p.getLessonId(), p.isCompleted(), p.getCompletedAt());
    }
}
