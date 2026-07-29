package com.eduportal.userservice.service;

import com.eduportal.userservice.dto.AuthResponse;
import com.eduportal.userservice.dto.LoginRequest;
import com.eduportal.userservice.dto.RegisterRequest;
import com.eduportal.userservice.entity.Role;
import com.eduportal.userservice.entity.User;
import com.eduportal.userservice.entity.UserProfile;
import com.eduportal.userservice.exception.DuplicateEmailException;
import com.eduportal.userservice.repository.RoleRepository;
import com.eduportal.userservice.repository.UserRepository;
import com.eduportal.userservice.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

/*
 * TEACHING: Service layer holds ALL business logic.
 *
 * @Transactional on register():
 * - Wraps the ENTIRE method in one DB transaction
 * - If saving user succeeds but role assignment fails → BOTH are rolled back
 * - Without @Transactional: partial data could be saved (user without role)
 *
 * Spring Security's authenticate() flow:
 * 1. Creates UsernamePasswordAuthenticationToken(email, password)
 * 2. Passes it to AuthenticationManager
 * 3. AuthenticationManager delegates to DaoAuthenticationProvider
 * 4. Provider calls loadUserByUsername(email), gets stored BCrypt hash
 * 5. Provider calls passwordEncoder.matches(inputPassword, storedHash)
 * 6. If matches: returns authenticated Authentication object
 * 7. If not: throws BadCredentialsException (caught in GlobalExceptionHandler → 401)
 *
 * Notice we throw DuplicateEmailException BEFORE trying to save.
 * This is "fail fast" - check constraints early rather than waiting for DB unique constraint violation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class    AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // 1. Check for duplicate email (fail fast)
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException(request.email());
        }

        // 2. Determine role
        Role.RoleName roleName = "INSTRUCTOR".equals(request.role())
                ? Role.RoleName.ROLE_INSTRUCTOR
                : Role.RoleName.ROLE_STUDENT;

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Role not found: " + roleName));

        // 3. Create User entity
        User user = new User(
                request.email(),
                passwordEncoder.encode(request.password()),  // NEVER store plaintext
                request.firstName(),
                request.lastName()
        );
        user.addRole(role);

        // 4. Create empty profile (OneToOne - both created together)
        UserProfile profile = new UserProfile(user);
        user.setProfile(profile);

        // 5. Save user (cascades to profile due to CascadeType.ALL)
        User savedUser = userRepository.save(user);
        log.info("Registered new user: {} with role {}", savedUser.getEmail(), roleName);

        // 6. Generate JWT for the newly registered user
        // Load UserDetails for token generation
        Set<String> roles = savedUser.getRoles().stream()
                .map(r -> r.getName().name())
                .collect(Collectors.toSet());

        // For token generation, build UserDetails from saved user
        org.springframework.security.core.userdetails.UserDetails userDetails =
                org.springframework.security.core.userdetails.User.builder()
                        .username(savedUser.getEmail())
                        .password(savedUser.getPassword())
                        .authorities(savedUser.getRoles().stream()
                                .map(r -> new org.springframework.security.core.authority.SimpleGrantedAuthority(r.getName().name()))
                                .collect(Collectors.toList()))
                        .build();

        String token = jwtUtil.generateToken(userDetails, savedUser.getId());

        return AuthResponse.of(token, savedUser.getId(), savedUser.getEmail(),
                savedUser.getFirstName(), savedUser.getLastName(), roles);
    }

    public AuthResponse login(LoginRequest request) {
        // authenticate() verifies email + password, throws BadCredentialsException if wrong
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("User not found after authentication"));

        String token = jwtUtil.generateToken(userDetails, user.getId());

        Set<String> roles = userDetails.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .collect(Collectors.toSet());

        log.info("User logged in: {}", user.getEmail());

        return AuthResponse.of(token, user.getId(), user.getEmail(),
                user.getFirstName(), user.getLastName(), roles);
    }
}
