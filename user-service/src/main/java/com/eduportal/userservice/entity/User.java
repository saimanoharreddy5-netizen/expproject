package com.eduportal.userservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/*
 * TEACHING: User entity demonstrates TWO relationship types:
 *
 * 1. @ManyToMany with User and Role:
 *    - A user can have multiple roles (student AND instructor)
 *    - A role can belong to many users
 *    - @JoinTable creates the "user_roles" bridge table in DB
 *    - FetchType.EAGER: roles are loaded IMMEDIATELY when User is loaded
 *      (needed because Spring Security needs roles synchronously)
 *
 * 2. @OneToOne with UserProfile:
 *    - One user has exactly one profile
 *    - mappedBy = "user" means the UserProfile entity owns this relationship
 *      (UserProfile has the @JoinColumn / foreign key)
 *    - CascadeType.ALL: if we save/delete User, profile is saved/deleted too
 *    - FetchType.LAZY: profile is NOT loaded until you call user.getProfile()
 *      (saves a DB join when you don't need profile data)
 *
 * Why @Getter/@Setter instead of @Data?
 * @Data generates equals/hashCode using ALL fields including collections.
 * This causes problems with Hibernate lazy-loaded collections (StackOverflow).
 * Best practice: use @Getter @Setter on entities, @Data only on simple DTOs.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 100)
    private String email;

    @Column(nullable = false)
    private String password;   // stored as BCrypt hash, NEVER plaintext

    @Column(nullable = false, length = 50)
    private String firstName;

    @Column(nullable = false, length = 50)
    private String lastName; 

    @Column(nullable = false)
    private boolean active = true;

    // ── @ManyToMany ──────────────────────────────────────────────────────────
    // Creates: user_roles(user_id, role_id) join table
    // EAGER because Spring Security needs roles when building UserDetails
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    // ── @OneToOne ─────────────────────────────────────────────────────────────
    // mappedBy = "user" means UserProfile has the FK column, not this table
    // This is the "inverse" side of the relationship (no FK here)
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private UserProfile profile;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Helper method for building User objects
    public User(String email, String password, String firstName, String lastName) {
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public void addRole(Role role) {
        this.roles.add(role);
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
