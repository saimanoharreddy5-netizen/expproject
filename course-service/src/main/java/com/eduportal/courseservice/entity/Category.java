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
 * TEACHING: Category is the "one" side of @OneToMany with Course.
 * One category has many courses.
 *
 * Notice: we do NOT cascade from Category to Courses.
 * Reason: deleting a "Science" category should NOT delete all courses in it.
 * Instead, we'd reassign courses to another category first.
 *
 * fetch = FetchType.LAZY (default for @OneToMany):
 * When you load a Category, its courses list is NOT loaded from DB.
 * Only when you call category.getCourses() does Hibernate issue a SELECT.
 * This is the right default - you rarely need all courses when just listing categories.
 */
@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    // mappedBy = "category" means: "Course entity has a field named 'category' that owns this relationship"
    // Without mappedBy, JPA would create a separate join table (wrong for @ManyToOne side)
    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    private List<Course> courses = new ArrayList<>();

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Category(String name, String description) {
        this.name = name;
        this.description = description;
    }
}
