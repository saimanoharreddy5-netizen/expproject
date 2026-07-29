package com.eduportal.userservice.security;

import com.eduportal.userservice.entity.User;
import com.eduportal.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

/*
 * TEACHING: UserDetailsService is Spring Security's interface for loading users.
 * We implement it so Spring Security knows HOW to find users in our database.
 *
 * loadUserByUsername(email) is called:
 * 1. During login: Spring calls this to get the stored user, then compares password hashes
 * 2. On each JWT request: JwtAuthenticationFilter calls this to build the Authentication object
 *
 * UserDetails (Spring interface) wraps our User entity and provides:
 * - getUsername() → email
 * - getPassword() → bcrypt hash
 * - getAuthorities() → roles as GrantedAuthority objects
 * - isAccountNonExpired(), isAccountNonLocked(), isCredentialsNonExpired(), isEnabled()
 *
 * @RequiredArgsConstructor (Lombok): generates constructor for all final fields
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmailWithRoles(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())  // bcrypt hash from DB
                .authorities(
                        user.getRoles().stream()
                                .map(role -> new SimpleGrantedAuthority(role.getName().name()))
                                .collect(Collectors.toList())
                )
                .accountExpired(false)
                .accountLocked(!user.isActive())
                .credentialsExpired(false)
                .disabled(!user.isActive())
                .build();
    }
}
