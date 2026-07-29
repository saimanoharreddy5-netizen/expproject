package com.eduportal.userservice.config;

import com.eduportal.userservice.security.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/*
 * TEACHING: @Configuration marks this as a bean definition class.
 * Methods annotated with @Bean register their return value as a Spring bean.
 *
 * PasswordEncoder:
 * - BCrypt is a one-way hashing function (you CANNOT reverse it)
 * - BCrypt automatically salts (random prefix) so same password → different hash each time
 * - matches() re-hashes the input with the stored salt and compares
 * - strength=12 means 2^12 = 4096 hashing rounds (more rounds = slower = harder to brute force)
 *
 * AuthenticationProvider:
 * - DaoAuthenticationProvider uses UserDetailsService + PasswordEncoder
 * - When login happens: loads user by email, compares BCrypt hashes
 *
 * AuthenticationManager:
 * - The main entry point for authentication
 * - authenticate() method triggers the provider chain
 * - We @Autowire it in AuthService to trigger login
 *
 * Why separate ApplicationConfig from SecurityConfig?
 * SecurityConfig uses beans defined here (AuthenticationProvider).
 * Separating avoids circular bean dependency issues.
 */
@Configuration
@RequiredArgsConstructor
public class ApplicationConfig {

    private final CustomUserDetailsService userDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }
}
