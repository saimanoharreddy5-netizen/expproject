package com.eduportal.enrollmentservice.config;

import com.eduportal.enrollmentservice.event.EnrollmentEvent;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaProducerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Bean
    public ProducerFactory<String, EnrollmentEvent> producerFactory() {
        Map<String, Object> config = new HashMap<>();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        // Don't add type headers - keeps the JSON clean and compatible with consumers
        config.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
        return new DefaultKafkaProducerFactory<>(config);
    }

    @Bean
    public KafkaTemplate<String, EnrollmentEvent> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }
}


/*What is Kafka?

Kafka is a distributed event streaming platform that acts as a message broker between producers and consumers.

Enrollment Service (Producer)
            |
            | publishes event
            ↓
Kafka Topic (enrollment-events)
            |
     ---------------------
     |        |         |
     ↓        ↓         ↓
Notification  Email   Analytics
 Service      Service   Service
(Consumers) (Consumers) (Consumers)
In your project

When a student enrolls:

Enrollment Service saves the enrollment in the database.
It creates an EnrollmentEvent.
It publishes the event to the enrollment-events Kafka topic.
Kafka stores the event.
Consumer services read the event and perform their work.
Why use Kafka here?
1. Loose Coupling

Enrollment Service does not directly call Email Service, Notification Service, or Analytics Service.

It simply says:

"A student enrolled. Here is the event."

Kafka takes care of delivering the event to interested consumers.

2. Asynchronous Processing

Enrollment Service does not wait for all other services to finish.

Student clicks Enroll
        ↓
Enrollment saved
        ↓
Event published to Kafka
        ↓
Response sent to user immediately

Meanwhile, in the background:

Email sent
Notification sent
Analytics updated

This makes the application faster.

3. Fault Tolerance

Your statement:

"Even if one service fails, another service works."

This is correct.

Example:

Kafka Topic
     |
     |----> Notification Service ✓
     |----> Analytics Service ✓
     |----> Email Service ✗ (down)

Notification and Analytics can still process the event.

When Email Service comes back up, it can consume the pending messages (depending on offsets and retention settings).

One small correction

Kafka itself doesn't "send messages without any failure." No system can guarantee that absolutely nothing can fail.

A more accurate statement is:

Kafka is designed to be highly reliable and fault-tolerant. It stores events durably and allows consumers to process them independently, so the failure of one consumer usually doesn't affect others.

***********------------Interview Answer ----------************

In our Education Portal application, Kafka is used as a message broker between microservices.
When a student enrolls in a course, the Enrollment Service publishes an EnrollmentEvent to the enrollment-events topic.
Multiple services such as Notification, Email, and Analytics consume this event asynchronously.
This provides loose coupling, better performance, scalability, and fault tolerance because the producer doesn't directly depend on the consumers, and the failure of one consumer doesn't stop others from processing the event.*/



/*Why not call other services directly?

Without Kafka:

Enrollment Service
      |
      +--> Notification Service
      |
      +--> Email Service
      |
      +--> Analytics Service

Problems:

Tight coupling between services.
If Email Service is down, enrollment may fail.
Enrollment Service has to wait for all services to respond.
More dependencies and slower response time.
With Kafka
Enrollment Service
      |
      | Publish Event
      ↓
Kafka Topic (enrollment-events)
      |
      +--> Notification Service
      +--> Email Service
      +--> Analytics Service

Enrollment Service only says:

"Student enrolled successfully."

It doesn't care who consumes the event.

Real-time example

Student enrolls in Java Course.

Enrollment Service saves:

Student ID : 101
Course ID  : 1
Course Name: Java Course

Then creates:

EnrollmentEvent event =
    new EnrollmentEvent(101L, 1L, "Java Course");       ****************************

and sends:

kafkaTemplate.send("enrollment-events", event);           *****************************

Kafka stores the message.

Now:

Notification Service

"Congratulations! You enrolled in Java Course."

Email Service

Email sent to student.

Analytics Service

Increase enrollment count for Java Course.

All these happen independently.

As a fresher, remember this line:

Database stores data permanently, whereas Kafka distributes events to other services asynchronously.*/
