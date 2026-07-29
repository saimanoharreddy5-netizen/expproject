package com.eduportal.userservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/*
 * TEACHING: This is a simple lookup/reference entity.
 * The enum RoleName gives us type-safety when assigning roles.
 * @Enumerated(EnumType.STRING) stores "ROLE_STUDENT" in DB instead of 0/1/2 (ordinal).
 * ALWAYS use EnumType.STRING - ordinal breaks if you reorder the enum.
 */
@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(unique = true, nullable = false, length = 30)
    private RoleName name;

    public Role(RoleName name) {
        this.name = name;
    }

    public enum RoleName {
        ROLE_STUDENT,
        ROLE_INSTRUCTOR,
        ROLE_ADMIN
    }
}
