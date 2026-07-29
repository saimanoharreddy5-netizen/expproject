package com.eduportal.courseservice.dto;

import com.eduportal.courseservice.entity.Module;

import java.time.LocalDateTime;
import java.util.List;

public record ModuleDto(
        Long id,
        String title,
        String description,
        Integer orderIndex,
        List<LessonDto> lessons,
        LocalDateTime createdAt
) {
    public static ModuleDto fromEntity(Module m) {
        List<LessonDto> lessons = m.getLessons().stream()
                .map(LessonDto::fromEntity)
                .toList();
        return new ModuleDto(m.getId(), m.getTitle(), m.getDescription(),
                m.getOrderIndex(), lessons, m.getCreatedAt());
    }

    // Without lessons (for list views - avoids loading lessons unnecessarily)
    public static ModuleDto fromEntityShallow(Module m) {
        return new ModuleDto(m.getId(), m.getTitle(), m.getDescription(),
                m.getOrderIndex(), List.of(), m.getCreatedAt());
    }
}
