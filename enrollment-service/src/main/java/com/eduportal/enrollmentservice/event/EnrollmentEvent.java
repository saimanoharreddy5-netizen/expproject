package com.eduportal.enrollmentservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// This object is serialized to JSON and sent to Kafka topic.
// notification-service deserializes the same class to process it.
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
