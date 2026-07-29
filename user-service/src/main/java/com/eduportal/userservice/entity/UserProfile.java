package com.eduportal.userservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/*
 * TEACHING: This is the "owning side" of the @OneToOne relationship.
 * The owning side is the one that HAS the foreign key column in its table.
 * Here: user_profiles table has a user_id column (FK to users table).
 *
 * @JoinColumn(name = "user_id") explicitly names the FK column.
 * unique = true ensures one profile per user at DB level (not just app level).
 *
 * Interview question: "How do you decide which side owns a relationship?"
 * Answer: The side with the FK column in its table is the owning side.
 * For @OneToOne: whichever makes more semantic sense. Profile belongs to User,
 * so Profile has the FK. User uses mappedBy to say "Profile already manages this."
 */
@Entity
@Table(name = "user_profiles")
@Getter
@Setter
@NoArgsConstructor
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // This is the owning side - has the FK column
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(length = 500)
    private String bio;

    @Column(length = 20)
    private String phone;

    private String profilePicUrl;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public UserProfile(User user) {
        this.user = user;
    }
}
