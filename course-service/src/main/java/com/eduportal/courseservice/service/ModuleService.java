package com.eduportal.courseservice.service;

import com.eduportal.courseservice.dto.CreateModuleRequest;
import com.eduportal.courseservice.dto.ModuleDto;
import com.eduportal.courseservice.entity.Course;
import com.eduportal.courseservice.entity.Module;
import com.eduportal.courseservice.exception.BadRequestException;
import com.eduportal.courseservice.exception.ResourceNotFoundException;
import com.eduportal.courseservice.repository.CourseRepository;
import com.eduportal.courseservice.repository.ModuleRepository;
import com.eduportal.courseservice.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ModuleService {

    private final ModuleRepository moduleRepository;
    private final CourseRepository courseRepository;

    @Transactional(readOnly = true)
    public List<ModuleDto> getModulesByCourse(Long courseId) {
        return moduleRepository.findByCourseIdOrderByOrderIndexAsc(courseId).stream()
                .map(ModuleDto::fromEntityShallow)
                .toList();
    }

    @Transactional
    public ModuleDto addModule(Long courseId, CreateModuleRequest request) {
        AuthenticatedUser user = getCurrentUser();
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course", courseId));

        if (!course.getInstructorId().equals(user.getUserId())) {
            throw new BadRequestException("You are not the instructor of this course");
        }

        int nextOrder = (int) moduleRepository.countByCourseId(courseId) + 1;

        Module module = new Module();
        module.setCourse(course);
        module.setTitle(request.title());
        module.setDescription(request.description());
        module.setOrderIndex(nextOrder);

        return ModuleDto.fromEntityShallow(moduleRepository.save(module));
    }

    @Transactional
    public void deleteModule(Long moduleId) {
        AuthenticatedUser user = getCurrentUser();
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module", moduleId));

        if (!module.getCourse().getInstructorId().equals(user.getUserId())) {
            throw new BadRequestException("You are not the instructor of this course");
        }
        moduleRepository.deleteById(moduleId);
    }

    private AuthenticatedUser getCurrentUser() {
        return (AuthenticatedUser) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
    }
}
