package com.eduportal.courseservice.service;

import com.eduportal.courseservice.client.UserServiceClient;
import com.eduportal.courseservice.dto.CourseDto;
import com.eduportal.courseservice.dto.CreateCourseRequest;
import com.eduportal.courseservice.dto.InstructorDto;
import com.eduportal.courseservice.dto.UpdateCourseRequest;
import com.eduportal.courseservice.entity.Category;
import com.eduportal.courseservice.entity.Course;
import com.eduportal.courseservice.exception.BadRequestException;
import com.eduportal.courseservice.exception.ResourceNotFoundException;
import com.eduportal.courseservice.repository.CategoryRepository;
import com.eduportal.courseservice.repository.CourseRepository;
import com.eduportal.courseservice.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourseService {

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;
    private final UserServiceClient userServiceClient;

    // Cache the published course catalog - most frequently accessed data
    @Cacheable(value = "courses", key = "#pageable.pageNumber + '-' + #pageable.pageSize")
    @Transactional(readOnly = true)
    public Page<CourseDto> getPublishedCourses(Pageable pageable) {
        return courseRepository.findByStatus(Course.CourseStatus.PUBLISHED, pageable)
                .map(CourseDto::fromEntityShallow);
    }

    @Transactional(readOnly = true)
    public CourseDto getCourseById(Long id) {
        Course course = courseRepository.findByIdWithModulesAndLessons(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", id));

        // Feign call to user-service to get instructor name
        String instructorName = getInstructorName(course.getInstructorId());
        return CourseDto.fromEntity(course, instructorName);
    }

    @Transactional(readOnly = true)
    public List<CourseDto> getMyCourses() {
        AuthenticatedUser user = getCurrentUser();
        return courseRepository.findByInstructorId(user.getUserId()).stream()
                .map(CourseDto::fromEntityShallow)
                .toList();
    }

    @CacheEvict(value = "courses", allEntries = true)
    @Transactional
    public CourseDto createCourse(CreateCourseRequest request) {
        AuthenticatedUser user = getCurrentUser();

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", request.categoryId()));

        Course course = new Course();
        course.setTitle(request.title());
        course.setDescription(request.description());
        course.setInstructorId(user.getUserId());
        course.setCategory(category);
        course.setPrice(request.price());
        course.setStatus(Course.CourseStatus.DRAFT);

        Course saved = courseRepository.save(course);
        log.info("Course created: {} by instructor {}", saved.getId(), user.getUserId());
        return CourseDto.fromEntityShallow(saved);
    }

    @CacheEvict(value = "courses", allEntries = true)
    @Transactional
    public CourseDto updateCourse(Long id, UpdateCourseRequest request) {
        AuthenticatedUser user = getCurrentUser();
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", id));

        // Only the instructor who owns the course can update it
        if (!course.getInstructorId().equals(user.getUserId())) {
            throw new BadRequestException("You are not the instructor of this course");
        }

        if (request.title() != null) course.setTitle(request.title());
        if (request.description() != null) course.setDescription(request.description());
        if (request.price() != null) course.setPrice(request.price());
        if (request.status() != null) course.setStatus(request.status());
        if (request.categoryId() != null) {
            Category category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", request.categoryId()));
            course.setCategory(category);
        }

        return CourseDto.fromEntityShallow(courseRepository.save(course));
    }

    @CacheEvict(value = "courses", allEntries = true)
    @Transactional
    public void deleteCourse(Long id) {
        AuthenticatedUser user = getCurrentUser();
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", id));

        if (!course.getInstructorId().equals(user.getUserId())) {
            throw new BadRequestException("You are not the instructor of this course");
        }
        courseRepository.deleteById(id);
    }

    private AuthenticatedUser getCurrentUser() {
        return (AuthenticatedUser) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
    }

    private String getInstructorName(Long instructorId) {
        try {
            InstructorDto instructor = userServiceClient.getUserById(instructorId);
            return instructor.firstName() + " " + instructor.lastName();
        } catch (Exception e) {
            log.warn("Could not fetch instructor {} from user-service: {}", instructorId, e.getMessage());
            return "Unknown";
        }
    }
}
