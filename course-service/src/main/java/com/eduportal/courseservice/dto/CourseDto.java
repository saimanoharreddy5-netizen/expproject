package com.eduportal.courseservice.dto;

import com.eduportal.courseservice.entity.Course;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CourseDto(
        Long id,
        String title,
        String description,
        Long instructorId,
        String instructorName,   // fetched from user-service via Feign
        CategoryDto category,
        BigDecimal price,
        String status,
        List<ModuleDto> modules,
        LocalDateTime createdAt
) {
    public static CourseDto fromEntity(Course c, String instructorName) {
        List<ModuleDto> modules = c.getModules().stream()
                .map(ModuleDto::fromEntity)
                .toList();
        CategoryDto cat = c.getCategory() != null ? CategoryDto.fromEntity(c.getCategory()) : null;
        return new CourseDto(c.getId(), c.getTitle(), c.getDescription(),
                c.getInstructorId(), instructorName, cat,
                c.getPrice(), c.getStatus().name(), modules, c.getCreatedAt());
    }

    // Shallow version for list endpoints (no modules, no Feign call overhead)
    public static CourseDto fromEntityShallow(Course c) {
        CategoryDto cat = c.getCategory() != null ? CategoryDto.fromEntity(c.getCategory()) : null;
        return new CourseDto(c.getId(), c.getTitle(), c.getDescription(),
                c.getInstructorId(), null, cat,
                c.getPrice(), c.getStatus().name(), List.of(), c.getCreatedAt());
    }
}
