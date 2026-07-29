package com.eduportal.courseservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/*
 * TEACHING: Course demonstrates TWO relationship types:
 *
 * 1. @ManyToOne with Category:
 *    - Many courses belong to ONE category
 *    - Course is the "owning side" (has the FK column: category_id)
 *    - FetchType.LAZY (default for @ManyToOne... wait: actually default for @ManyToOne is EAGER!)
 *    - Best practice: ALWAYS explicitly set FetchType.LAZY on @ManyToOne
 *    - EAGER on @ManyToOne can cause performance issues if many courses are loaded
 *
 * 2. @OneToMany with Module:
 *    - One course has MANY modules
 *    - modules list is the "inverse side" (Module has the FK course_id)
 *    - mappedBy = "course" → refers to the field in Module that owns the relationship
 *    - CascadeType.ALL: saving/deleting Course saves/deletes all its Modules
 *    - orphanRemoval = true: if you remove a Module from this list, it's DELETED from DB
 *    - Use orphanRemoval when children shouldn't exist without the parent
 *
 * instructorId: stores the ID from user-service.
 * Cross-service foreign key - we don't have a JPA @ManyToOne to User here because
 * User lives in a DIFFERENT database (user-service's edu_users schema).
 * This is the "Reference by ID only" pattern for microservices.
 */
@Entity
@Table(name = "courses")
@Getter
@Setter
@NoArgsConstructor
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String description;

    // Cross-service reference: stores the user-service User ID
    @Column(nullable = false)
    private Long instructorId;

    // ── @ManyToOne ────────────────────────────────────────────────────────────
    // category_id FK column in courses table. LAZY = don't load category unless asked.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CourseStatus status = CourseStatus.DRAFT;

    // ── @OneToMany ────────────────────────────────────────────────────────────
    // Cascade: changes to Course propagate to Modules.
    // orphanRemoval: modules removed from this list get deleted from DB.
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("orderIndex ASC")  // always sorted by orderIndex
    private List<Module> modules = new ArrayList<>();

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public void addModule(Module module) {
        modules.add(module);
        module.setCourse(this);
    }

    public void removeModule(Module module) {
        modules.remove(module);
        module.setCourse(null);
    }

    public enum CourseStatus {
        DRAFT, PUBLISHED, ARCHIVED
    }
}
