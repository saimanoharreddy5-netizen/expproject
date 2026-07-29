package com.eduportal.enrollmentservice.dto;

import com.eduportal.enrollmentservice.entity.Enrollment;

import java.time.LocalDateTime;
import java.util.List;

public record EnrollmentDto(
        Long id,
        Long studentId,
        Long courseId,
        String status,
        LocalDateTime enrolledAt,
        LocalDateTime completedAt,
        List<ProgressDto> progress
) {
    public static EnrollmentDto fromEntity(Enrollment e) {
        List<ProgressDto> progress = e.getLessonProgresses().stream()
                .map(ProgressDto::fromEntity).toList();
        return new EnrollmentDto(e.getId(), e.getStudentId(), e.getCourseId(),
                e.getStatus().name(), e.getEnrolledAt(), e.getCompletedAt(), progress);
    }

    public static EnrollmentDto fromEntityShallow(Enrollment e) {
        return new EnrollmentDto(e.getId(), e.getStudentId(), e.getCourseId(),
                e.getStatus().name(), e.getEnrolledAt(), e.getCompletedAt(), List.of());
    }
}
