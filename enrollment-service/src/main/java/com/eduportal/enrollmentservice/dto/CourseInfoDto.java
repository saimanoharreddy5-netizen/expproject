package com.eduportal.enrollmentservice.dto;

// Minimal DTO matching course-service's CourseDto - only fields we need
public record CourseInfoDto(Long id, String title, String status) {}
