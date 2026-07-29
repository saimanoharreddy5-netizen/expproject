package com.eduportal.userservice.config;

import com.eduportal.userservice.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/*
 * TEACHING: Spring Boot 3.x Security configuration (Spring Security 6).
 * The old WebSecurityConfigurerAdapter is REMOVED. We use @Bean SecurityFilterChain.
 *
 * SessionCreationPolicy.STATELESS:
 * - Server does NOT create HTTP sessions
 * - No JSESSIONID cookie
 * - Each request must carry its own credentials (JWT in header)
 * - This is required for REST APIs and microservices
 *   (stateful sessions don't scale horizontally - only one server knows the session)
 *
 * CSRF (Cross-Site Request Forgery):
 * - CSRF attacks exploit browser's automatic cookie sending
 * - Since we use JWT in header (not cookie), CSRF is not applicable → disable it
 * - If you were using cookie-based sessions, CSRF protection would be mandatory
 *
 * @EnableMethodSecurity enables @PreAuthorize on controller methods
 * Example: @PreAuthorize("hasRole('INSTRUCTOR')") on a method
 *
 * Filter order matters:
 * JwtAuthenticationFilter runs BEFORE UsernamePasswordAuthenticationFilter
 * So JWT is checked first on every request.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF - not needed for stateless JWT APIs
                .csrf(AbstractHttpConfigurer::disable)

                // Define which endpoints are public vs protected
                .authorizeHttpRequests(auth -> auth
                        // Public: no token needed
                        .requestMatchers("/api/auth/**").permitAll()
                        // Internal: for other microservices to call (protected by network in prod)
                        .requestMatchers("/api/users/internal/**").permitAll()
                        // Everything else requires valid JWT
                        .anyRequest().authenticated()
                )

                // STATELESS: no sessions, no cookies
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // Use our DaoAuthenticationProvider (email + BCrypt)
                .authenticationProvider(authenticationProvider)

                // Add JWT filter before Spring's default UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
