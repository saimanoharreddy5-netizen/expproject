package com.eduportal.courseservice.controller;

import com.eduportal.courseservice.dto.CreateModuleRequest;
import com.eduportal.courseservice.dto.ModuleDto;
import com.eduportal.courseservice.service.ModuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ModuleController {

    private final ModuleService moduleService;

    @GetMapping("/courses/{courseId}/modules")
    public ResponseEntity<List<ModuleDto>> getModules(@PathVariable Long courseId) {
        return ResponseEntity.ok(moduleService.getModulesByCourse(courseId));
    }

    @PostMapping("/courses/{courseId}/modules")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ModuleDto> addModule(@PathVariable Long courseId,
                                                @Valid @RequestBody CreateModuleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(moduleService.addModule(courseId, request));
    }

    @DeleteMapping("/modules/{moduleId}")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<Void> deleteModule(@PathVariable Long moduleId) {
        moduleService.deleteModule(moduleId);
        return ResponseEntity.noContent().build();
    }
}
