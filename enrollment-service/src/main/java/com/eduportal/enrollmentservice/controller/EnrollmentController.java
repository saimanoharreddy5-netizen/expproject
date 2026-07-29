package com.eduportal.enrollmentservice.controller;

import com.eduportal.enrollmentservice.dto.EnrollRequest;
import com.eduportal.enrollmentservice.dto.EnrollmentDto;
import com.eduportal.enrollmentservice.dto.UpdateProgressRequest;
import com.eduportal.enrollmentservice.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    // POST /api/enrollments - enroll in a course
    @PostMapping
    public ResponseEntity<EnrollmentDto> enroll(@Valid @RequestBody EnrollRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollmentService.enroll(request));
    }

    // GET /api/enrollments/my - get all my enrollments
    @GetMapping("/my")
    public ResponseEntity<List<EnrollmentDto>> getMyEnrollments() {
        return ResponseEntity.ok(enrollmentService.getMyEnrollments());
    }

    // GET /api/enrollments/{id} - get one enrollment with full progress
    @GetMapping("/{id}")
    public ResponseEntity<EnrollmentDto> getEnrollment(@PathVariable Long id) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentWithProgress(id));
    }

    // PUT /api/enrollments/{id}/progress - mark a lesson as complete/incomplete
    @PutMapping("/{id}/progress")
    public ResponseEntity<EnrollmentDto> updateProgress(@PathVariable Long id,
                                                         @Valid @RequestBody UpdateProgressRequest request) {
        return ResponseEntity.ok(enrollmentService.updateProgress(id, request));
    }

    // DELETE /api/enrollments/{id} - drop (unenroll from) a course
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> dropEnrollment(@PathVariable Long id) {
        enrollmentService.dropEnrollment(id);
        return ResponseEntity.noContent().build();
    }
}
