package com.eduportal.enrollmentservice.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import java.util.Collection;

@Getter
public class AuthenticatedUser {
    private final Long userId;
    private final String email;
    private final Collection<? extends GrantedAuthority> authorities;

    public AuthenticatedUser(Long userId, String email,
                             Collection<? extends GrantedAuthority> authorities) {
        this.userId = userId;
        this.email = email;
        this.authorities = authorities;
    }
}
