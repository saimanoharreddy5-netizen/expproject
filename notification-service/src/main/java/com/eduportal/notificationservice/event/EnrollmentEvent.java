package com.eduportal.notificationservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// Mirror of enrollment-service's EnrollmentEvent - must match the JSON structure exactly
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentEvent {

    private Long enrollmentId;
    private Long studentId;
    private String studentEmail;
    private Long courseId;
    private String courseTitle;
    private EventType eventType;
    private LocalDateTime occurredAt;

    public enum EventType {
        ENROLLED, DROPPED, COMPLETED
    }
}
