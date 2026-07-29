package com.eduportal.courseservice.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

// Custom principal stored in SecurityContextHolder for non-auth services.
// Holds userId extracted from JWT claims - avoids extra DB/Feign call per request.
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
