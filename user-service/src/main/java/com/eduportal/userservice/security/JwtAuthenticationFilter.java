package com.eduportal.userservice.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/*
 * TEACHING: OncePerRequestFilter runs ONCE per HTTP request (Spring's guarantee).
 * This filter intercepts every request and checks for a JWT token.
 *
 * Spring Security Filter Chain order (simplified):
 *   Request → ... → JwtAuthenticationFilter → ... → Controller
 *
 * What this filter does:
 * 1. Read "Authorization" header
 * 2. Extract token from "Bearer <token>"
 * 3. Parse email from token
 * 4. Load user from DB
 * 5. Validate token (signature + expiry)
 * 6. Set Authentication in SecurityContextHolder
 *    → This tells Spring Security: "This request is authenticated as X with roles Y"
 * 7. Continue the filter chain
 *
 * If no token (public endpoints): skips steps 3-6, continues chain.
 * SecurityConfig handles what happens to unauthenticated requests reaching protected endpoints.
 *
 * SecurityContextHolder uses ThreadLocal storage - each request thread has its own copy.
 * This is why authentication is per-request, not shared between requests.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        // No token: just continue, SecurityConfig will handle if endpoint is protected
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String jwt = authHeader.substring(7); // remove "Bearer " prefix

        try {
            final String userEmail = jwtUtil.extractEmail(jwt);

            // Only process if email extracted AND no existing authentication
            // (prevents re-authenticating on an already-authenticated request)
            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);

                if (jwtUtil.isTokenValid(jwt, userDetails)) {
                    // Create authentication token WITH authorities (roles)
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,                           // credentials null after authentication
                                    userDetails.getAuthorities()    // roles from UserDetails
                            );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // This is the KEY step: tells Spring Security this request is authenticated
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    log.debug("Authenticated user: {}", userEmail);
                }
            }
        } catch (Exception ex) {
            // Token is invalid/expired: log and continue WITHOUT setting authentication
            // SecurityConfig will return 401 for protected endpoints
            log.warn("JWT validation failed: {}", ex.getMessage());
        }

        filterChain.doFilter(request, response);
    }
}
