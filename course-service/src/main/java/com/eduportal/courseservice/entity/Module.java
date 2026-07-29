package com.eduportal.courseservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/*
 * TEACHING: Module is in the MIDDLE of a 3-level hierarchy:
 *   Category → Course → Module → Lesson
 *
 * Module is the "many" side to Course (@ManyToOne Course)
 *   → Module table has course_id FK column
 *
 * Module is the "one" side to Lesson (@OneToMany lessons)
 *   → Lesson table has module_id FK column
 *
 * This demonstrates a chain of relationships.
 * When you call courseRepository.findById(id) and access course.getModules().get(0).getLessons(),
 * Hibernate fires 3 queries (LAZY loading at each level):
 *   1. SELECT course WHERE id = ?
 *   2. SELECT modules WHERE course_id = ?    (when you call getModules())
 *   3. SELECT lessons WHERE module_id = ?    (when you call getLessons())
 *
 * To prevent this, we use JOIN FETCH in repository queries when we need full data.
 *
 * orderIndex: used to maintain display order of modules in a course.
 * Business logic: when creating module, set orderIndex = current module count + 1.
 */
@Entity
@Table(name = "modules")
@Getter
@Setter
@NoArgsConstructor
public class Module {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The "many" side: Module has the FK (course_id). This is the owning side.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private Integer orderIndex;

    @OneToMany(mappedBy = "module", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("orderIndex ASC")
    private List<Lesson> lessons = new ArrayList<>();

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public void addLesson(Lesson lesson) {
        lessons.add(lesson);
        lesson.setModule(this);
    }
}
