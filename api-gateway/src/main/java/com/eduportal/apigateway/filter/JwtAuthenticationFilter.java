package com.eduportal.apigateway.filter;

import com.eduportal.apigateway.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

// GlobalFilter applies to ALL routes. Runs before request is forwarded to downstream service.
// This is WebFlux (reactive) - returns Mono<Void> instead of void, uses ServerWebExchange
// instead of HttpServletRequest/HttpServletResponse
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtUtil jwtUtil;

    // Paths that do NOT require a JWT token
    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/auth/register",
            "/api/auth/login",
            "/api/courses",          // browsing the catalog
            "/api/categories"        // listing categories
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().toString();

        // Allow public paths through without JWT
        boolean isPublic = PUBLIC_PATHS.stream().anyMatch(path::startsWith)
                || (path.startsWith("/api/courses/") && exchange.getRequest().getMethod().name().equals("GET"))
                || (path.startsWith("/api/modules/") && exchange.getRequest().getMethod().name().equals("GET"))
                || (path.startsWith("/api/lessons/") && exchange.getRequest().getMethod().name().equals("GET"));

        if (isPublic) {
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.warn("Missing or invalid Authorization header for path: {}", path);
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7);

        if (!jwtUtil.isTokenValid(token)) {
            log.warn("Invalid or expired JWT token for path: {}", path);
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        // Token is valid — forward request to downstream service as-is
        // The downstream service's own JwtAuthFilter will also validate and extract claims
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return -1; // Run before all other filters (lower = higher priority)
    }
}
