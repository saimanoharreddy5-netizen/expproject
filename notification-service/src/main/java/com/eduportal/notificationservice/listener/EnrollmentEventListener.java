package com.eduportal.notificationservice.listener;

import com.eduportal.notificationservice.event.EnrollmentEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class EnrollmentEventListener {

    // @KafkaListener: Spring creates a Kafka consumer for this topic + group.
    // groupId = "notification-service-group": all instances of this service share this group.
    // Kafka ensures each message is delivered to only ONE instance in the group.
    // If you run 2 notification-service instances, messages are load-balanced between them.
    @KafkaListener(
            topics = "${kafka.topics.enrollment-events}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void handleEnrollmentEvent(EnrollmentEvent event) {
        log.info("Received enrollment event: type={}, student={}, course={}",
                event.getEventType(), event.getStudentEmail(), event.getCourseTitle());

        switch (event.getEventType()) {
            case ENROLLED -> sendEnrollmentConfirmation(event);
            case DROPPED -> sendDropConfirmation(event);
            case COMPLETED -> sendCompletionCertificate(event);
        }
    }

    private void sendEnrollmentConfirmation(EnrollmentEvent event) {
        // In production: send actual email via SendGrid / SES / JavaMailSender
        // For now: log what WOULD be sent
        log.info("NOTIFICATION [EMAIL] → To: {} | Subject: Welcome to '{}' | " +
                        "Body: You have successfully enrolled. Enrollment ID: {}",
                event.getStudentEmail(), event.getCourseTitle(), event.getEnrollmentId());
    }

    private void sendDropConfirmation(EnrollmentEvent event) {
        log.info("NOTIFICATION [EMAIL] → To: {} | Subject: Dropped '{}' | " +
                        "Body: You have dropped enrollment ID: {}",
                event.getStudentEmail(), event.getCourseTitle(), event.getEnrollmentId());
    }

    private void sendCompletionCertificate(EnrollmentEvent event) {
        log.info("NOTIFICATION [EMAIL] → To: {} | Subject: Certificate for '{}' | " +
                        "Body: Congratulations! You have completed the course.",
                event.getStudentEmail(), event.getCourseTitle());
    }
}
