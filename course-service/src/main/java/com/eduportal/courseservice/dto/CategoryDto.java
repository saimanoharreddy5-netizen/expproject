package com.eduportal.courseservice.dto;

import com.eduportal.courseservice.entity.Category;

import java.time.LocalDateTime;

public record CategoryDto(Long id, String name, String description, LocalDateTime createdAt) {

    public static CategoryDto fromEntity(Category c) {
        return new CategoryDto(c.getId(), c.getName(), c.getDescription(), c.getCreatedAt());
    }                        //
}                           //CategoryDto dto = CategoryDto.fromEntity(category); ila untadi actually
