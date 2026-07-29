package com.eduportal.courseservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/*
 * TEACHING: Lesson is the leaf node - no children.
 * It only has a @ManyToOne to Module (owns the FK: module_id).
 *
 * @Lob on content: stores as LONGTEXT in MySQL (large text content for lesson material).
 * Without @Lob: VARCHAR(255) which isn't enough for lesson content.
 *
 * Interview question about @Column(columnDefinition = "TEXT"):
 * Alternative to @Lob for specifying column type explicitly.
 * We use @Lob here because it's JPA-standard (not MySQL-specific).
 */
@Entity
@Table(name = "lessons")
@Getter
@Setter
@NoArgsConstructor
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id", nullable = false)
    private Module module;

    @Column(nullable = false, length = 200)
    private String title;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LessonType type;

    private Integer durationMinutes;

    @Column(nullable = false)
    private Integer orderIndex;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum LessonType {
        VIDEO, TEXT, QUIZ, ASSIGNMENT
    }
}
