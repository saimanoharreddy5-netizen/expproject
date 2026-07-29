package com.eduportal.courseservice.service;

import com.eduportal.courseservice.dto.CreateLessonRequest;
import com.eduportal.courseservice.dto.LessonDto;
import com.eduportal.courseservice.entity.Lesson;
import com.eduportal.courseservice.entity.Module;
import com.eduportal.courseservice.exception.BadRequestException;
import com.eduportal.courseservice.exception.ResourceNotFoundException;
import com.eduportal.courseservice.repository.LessonRepository;
import com.eduportal.courseservice.repository.ModuleRepository;
import com.eduportal.courseservice.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LessonService {

    private final LessonRepository lessonRepository;
    private final ModuleRepository moduleRepository;

    @Transactional(readOnly = true)
    public List<LessonDto> getLessonsByModule(Long moduleId) {
        return lessonRepository.findByModuleIdOrderByOrderIndexAsc(moduleId).stream()
                .map(LessonDto::fromEntity)
                .toList();
    }

    @Transactional
    public LessonDto addLesson(Long moduleId, CreateLessonRequest request) {
        AuthenticatedUser user = getCurrentUser();
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module", moduleId));

        if (!module.getCourse().getInstructorId().equals(user.getUserId())) {
            throw new BadRequestException("You are not the instructor of this course");
        }

        int nextOrder = (int) lessonRepository.countByModuleId(moduleId) + 1;

        Lesson lesson = new Lesson();
        lesson.setModule(module);
        lesson.setTitle(request.title());
        lesson.setContent(request.content());
        lesson.setType(request.type());
        lesson.setDurationMinutes(request.durationMinutes());
        lesson.setOrderIndex(nextOrder);

        return LessonDto.fromEntity(lessonRepository.save(lesson));
    }

    @Transactional
    public void deleteLesson(Long lessonId) {
        AuthenticatedUser user = getCurrentUser();
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson", lessonId));

        if (!lesson.getModule().getCourse().getInstructorId().equals(user.getUserId())) {
            throw new BadRequestException("You are not the instructor of this course");
        }
        lessonRepository.deleteById(lessonId);
    }

    private AuthenticatedUser getCurrentUser() {
        return (AuthenticatedUser) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
    }
}
