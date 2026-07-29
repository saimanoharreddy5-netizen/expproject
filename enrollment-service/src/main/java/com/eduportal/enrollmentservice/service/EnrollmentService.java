package com.eduportal.enrollmentservice.service;

import com.eduportal.enrollmentservice.client.CourseServiceClient;
import com.eduportal.enrollmentservice.dto.CourseInfoDto;
import com.eduportal.enrollmentservice.dto.EnrollRequest;
import com.eduportal.enrollmentservice.dto.EnrollmentDto;
import com.eduportal.enrollmentservice.dto.UpdateProgressRequest;
import com.eduportal.enrollmentservice.entity.Enrollment;
import com.eduportal.enrollmentservice.entity.LessonProgress;
import com.eduportal.enrollmentservice.event.EnrollmentEvent;
import com.eduportal.enrollmentservice.exception.BadRequestException;
import com.eduportal.enrollmentservice.exception.ResourceNotFoundException;
import com.eduportal.enrollmentservice.repository.EnrollmentRepository;
import com.eduportal.enrollmentservice.repository.LessonProgressRepository;
import com.eduportal.enrollmentservice.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final LessonProgressRepository progressRepository;
    private final CourseServiceClient courseServiceClient;
    private final KafkaTemplate<String, EnrollmentEvent> kafkaTemplate;

    @Value("${kafka.topics.enrollment-events}")
    private String enrollmentTopic;

    @Transactional
    public EnrollmentDto enroll(EnrollRequest request) {
        AuthenticatedUser user = getCurrentUser();

        // Check not already enrolled
        if (enrollmentRepository.existsByStudentIdAndCourseId(user.getUserId(), request.courseId())) {
            throw new BadRequestException("You are already enrolled in this course");
        }

        // Verify course exists and is published via Feign call to course-service
        CourseInfoDto course;
        try {
            course = courseServiceClient.getCourseById(request.courseId());
        } catch (Exception e) {
            throw new BadRequestException("Course not found or unavailable: " + request.courseId());
        }

        if (!"PUBLISHED".equals(course.status())) {
            throw new BadRequestException("Course is not available for enrollment");
        }

        Enrollment enrollment = new Enrollment(user.getUserId(), request.courseId());
        Enrollment saved = enrollmentRepository.save(enrollment);

        // Publish Kafka event - async notification (fire and forget)
        publishEvent(saved, user.getEmail(), course.title(), EnrollmentEvent.EventType.ENROLLED);

        log.info("Student {} enrolled in course {}", user.getUserId(), request.courseId());
        return EnrollmentDto.fromEntityShallow(saved);
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDto> getMyEnrollments() {
        AuthenticatedUser user = getCurrentUser();
        return enrollmentRepository.findByStudentId(user.getUserId()).stream()
                .map(EnrollmentDto::fromEntityShallow)
                .toList();
    }

    @Transactional(readOnly = true)
    public EnrollmentDto getEnrollmentWithProgress(Long enrollmentId) {
        Enrollment enrollment = getOwnedEnrollment(enrollmentId);
        return EnrollmentDto.fromEntity(enrollment);
    }

    @Transactional
    public EnrollmentDto updateProgress(Long enrollmentId, UpdateProgressRequest request) {
        Enrollment enrollment = getOwnedEnrollment(enrollmentId);

        // Find existing progress or create new
        LessonProgress progress = progressRepository
                .findByEnrollmentIdAndLessonId(enrollmentId, request.lessonId())
                .orElse(new LessonProgress(enrollment, request.lessonId()));

        progress.setCompleted(request.completed());
        if (Boolean.TRUE.equals(request.completed())) {
            progress.setCompletedAt(LocalDateTime.now());
        }
        progressRepository.save(progress);

        // Check if all lessons completed → mark enrollment as COMPLETED
        // (Simplified: in real world you'd check total lesson count from course-service)
        log.info("Progress updated: enrollment={}, lesson={}, completed={}",
                enrollmentId, request.lessonId(), request.completed());

        return EnrollmentDto.fromEntityShallow(enrollment);
    }

    @Transactional
    public void dropEnrollment(Long enrollmentId) {
        AuthenticatedUser user = getCurrentUser();
        Enrollment enrollment = getOwnedEnrollment(enrollmentId);

        if (enrollment.getStatus() == Enrollment.EnrollmentStatus.DROPPED) {
            throw new BadRequestException("Already dropped this enrollment");
        }

        enrollment.setStatus(Enrollment.EnrollmentStatus.DROPPED);
        enrollmentRepository.save(enrollment);

        publishEvent(enrollment, user.getEmail(), "Course", EnrollmentEvent.EventType.DROPPED);
        log.info("Student {} dropped enrollment {}", user.getUserId(), enrollmentId);
    }

    private Enrollment getOwnedEnrollment(Long enrollmentId) {
        AuthenticatedUser user = getCurrentUser();
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", enrollmentId));
        if (!enrollment.getStudentId().equals(user.getUserId())) {
            throw new BadRequestException("This enrollment does not belong to you");
        }
        return enrollment;
    }

    private void publishEvent(Enrollment enrollment, String studentEmail,
                               String courseTitle, EnrollmentEvent.EventType type) {
        try {
            EnrollmentEvent event = new EnrollmentEvent(
                    enrollment.getId(), enrollment.getStudentId(), studentEmail,
                    enrollment.getCourseId(), courseTitle, type, LocalDateTime.now());
            kafkaTemplate.send(enrollmentTopic, String.valueOf(enrollment.getId()), event);
            log.info("Published Kafka event: {} for enrollment {}", type, enrollment.getId());
        } catch (Exception e) {
            // Non-critical: log and continue. Kafka being down should not fail enrollment.
            log.error("Failed to publish Kafka event: {}", e.getMessage());
        }
    }

    private AuthenticatedUser getCurrentUser() {
        return (AuthenticatedUser) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
    }
}
